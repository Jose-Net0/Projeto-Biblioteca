package org.iftm.modelo_api_rest.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import org.iftm.modelo_api_rest.dto.ItemEmprestimoResponse;
import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.entities.ItemEmprestimo;
import org.iftm.modelo_api_rest.entities.RegraEmprestimo;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.StatusReserva;
import org.iftm.modelo_api_rest.exceptions.RecursoNaoEncontradoException;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.ReservaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ciclo de vida individual de cada exemplar emprestado:
 * devolução (com cálculo automático de multa), renovação e baixa de multa.
 */
@Service
public class ItemEmprestimoService {

    private final ItemEmprestimoRepository itemRepository;
    private final ReservaRepository reservaRepository;
    private final BloqueioRepository bloqueioRepository;
    private final RegraEmprestimoService regraService;
    private final CalculadoraEmprestimo calculadora;
    private final Clock clock;

    public ItemEmprestimoService(ItemEmprestimoRepository itemRepository,
                                 ReservaRepository reservaRepository,
                                 BloqueioRepository bloqueioRepository,
                                 RegraEmprestimoService regraService,
                                 CalculadoraEmprestimo calculadora,
                                 Clock clock) {
        this.itemRepository = itemRepository;
        this.reservaRepository = reservaRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.regraService = regraService;
        this.calculadora = calculadora;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<ItemEmprestimoResponse> buscar(StatusItemEmprestimo status, boolean apenasAtrasados,
                                                       boolean apenasMultas, Long usuarioId, String busca,
                                                       Pageable pageable) {
        LocalDate hoje = LocalDate.now(clock);
        return PageResponse.of(
                itemRepository.buscar(status, apenasAtrasados, apenasMultas, usuarioId, Filtros.like(busca), hoje, pageable),
                i -> ItemEmprestimoResponse.from(i, hoje));
    }

    @Transactional
    public ItemEmprestimoResponse devolver(Long itemId) {
        ItemEmprestimo item = obter(itemId);
        if (!item.isAtivo()) {
            throw new RegraNegocioException("Este item já foi devolvido.");
        }
        LocalDate hoje = LocalDate.now(clock);
        RegraEmprestimo regra = regraService.regraAtiva(item.getEmprestimo().getUsuario().getTipoUsuario());
        BigDecimal multa = calculadora.calcularMulta(item.getDataDevolucaoPrevista(), hoje, regra);

        item.registrarDevolucao(hoje, multa);
        item.getLivro().devolverExemplar();

        // UC005 RN01: bloqueio automático quando atraso > 10 dias ou multa acumulada > R$ 50,00
        long diasAtraso = calculadora.diasDeAtraso(item.getDataDevolucaoPrevista(), hoje);
        Usuario leitor = item.getEmprestimo().getUsuario();
        BigDecimal multasAcumuladas = itemRepository.somarMultasPendentesPorUsuario(leitor.getCodigoUsuario()).add(multa);
        if ((diasAtraso > 10 || multasAcumuladas.compareTo(new BigDecimal("50.00")) > 0)
                && !bloqueioRepository.existeBloqueioVigente(leitor.getCodigoUsuario(), hoje)) {
            org.iftm.modelo_api_rest.entities.Bloqueio auto = new org.iftm.modelo_api_rest.entities.Bloqueio();
            auto.setUsuario(leitor);
            auto.setMotivo("Bloqueio automático (RN01): atraso superior a 10 dias ou multa acima de R$ 50,00");
            auto.setDataInicio(hoje);
            auto.setDataFim(hoje.plusDays(15));
            bloqueioRepository.save(auto);
        }
        return ItemEmprestimoResponse.from(item, hoje);
    }

    @Transactional
    public ItemEmprestimoResponse renovar(Long itemId) {
        ItemEmprestimo item = obter(itemId);
        if (!item.isAtivo()) {
            throw new RegraNegocioException("Não é possível renovar um item já devolvido.");
        }
        LocalDate hoje = LocalDate.now(clock);
        if (item.isAtrasado(hoje)) {
            throw new RegraNegocioException("Item em atraso não pode ser renovado — realize a devolução.");
        }
        Usuario usuario = item.getEmprestimo().getUsuario();
        if (bloqueioRepository.existeBloqueioVigente(usuario.getCodigoUsuario(), hoje)) {
            throw new RegraNegocioException("Leitor possui bloqueio vigente e não pode renovar empréstimos.");
        }
        RegraEmprestimo regra = regraService.regraAtiva(usuario.getTipoUsuario());
        if (item.getRenovacoes() >= regra.getLimiteRenovacoes()) {
            throw new RegraNegocioException(
                    "Limite de " + regra.getLimiteRenovacoes() + " renovação(ões) atingido para este item.");
        }
        long reservasAtivas = reservaRepository.countByLivroCodigoAndStatus(
                item.getLivro().getCodigo(), StatusReserva.ATIVA);
        if (reservasAtivas > 0) {
            throw new RegraNegocioException("Não é possível renovar: há leitores aguardando este título na fila de reserva.");
        }

        LocalDate base = item.getDataDevolucaoPrevista().isAfter(hoje) ? item.getDataDevolucaoPrevista() : hoje;
        item.renovar(calculadora.somarDiasUteis(base, regra.getPrazoDias()));
        return ItemEmprestimoResponse.from(item, hoje);
    }

    @Transactional
    public ItemEmprestimoResponse quitarMulta(Long itemId) {
        ItemEmprestimo item = obter(itemId);
        if (!item.isMultaPendente()) {
            throw new RegraNegocioException("Este item não possui multa pendente.");
        }
        item.quitarMulta();
        return ItemEmprestimoResponse.from(item, LocalDate.now(clock));
    }

    private ItemEmprestimo obter(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item de empréstimo", id));
    }
}
