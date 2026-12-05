package org.iftm.modelo_api_rest.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.iftm.modelo_api_rest.dto.EmprestimoRequest;
import org.iftm.modelo_api_rest.dto.EmprestimoResponse;
import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.entities.Emprestimo;
import org.iftm.modelo_api_rest.entities.ItemEmprestimo;
import org.iftm.modelo_api_rest.entities.Livro;
import org.iftm.modelo_api_rest.entities.RegraEmprestimo;
import org.iftm.modelo_api_rest.entities.Reserva;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.StatusReserva;
import org.iftm.modelo_api_rest.exceptions.RecursoNaoEncontradoException;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.EmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.ReservaRepository;
import org.iftm.modelo_api_rest.security.UsuarioAutenticado;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Caso de uso central do sistema: registrar empréstimos respeitando
 * elegibilidade do leitor, limites do perfil, estoque e fila de reservas.
 */
@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final ItemEmprestimoRepository itemRepository;
    private final BloqueioRepository bloqueioRepository;
    private final ReservaRepository reservaRepository;
    private final UsuarioService usuarioService;
    private final LivroService livroService;
    private final RegraEmprestimoService regraService;
    private final CalculadoraEmprestimo calculadora;
    private final ComprovantePdfGenerator pdfGenerator;
    private final UsuarioAutenticado autenticado;
    private final Clock clock;

    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             ItemEmprestimoRepository itemRepository,
                             BloqueioRepository bloqueioRepository,
                             ReservaRepository reservaRepository,
                             UsuarioService usuarioService,
                             LivroService livroService,
                             RegraEmprestimoService regraService,
                             CalculadoraEmprestimo calculadora,
                             ComprovantePdfGenerator pdfGenerator,
                             UsuarioAutenticado autenticado,
                             Clock clock) {
        this.emprestimoRepository = emprestimoRepository;
        this.itemRepository = itemRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.reservaRepository = reservaRepository;
        this.usuarioService = usuarioService;
        this.livroService = livroService;
        this.regraService = regraService;
        this.calculadora = calculadora;
        this.pdfGenerator = pdfGenerator;
        this.autenticado = autenticado;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<EmprestimoResponse> buscar(Long usuarioId, String busca, Pageable pageable) {
        LocalDate hoje = LocalDate.now(clock);
        return PageResponse.of(emprestimoRepository.buscar(usuarioId, Filtros.like(busca), pageable),
                e -> EmprestimoResponse.from(e, hoje));
    }

    @Transactional(readOnly = true)
    public EmprestimoResponse buscarPorId(Long id) {
        return EmprestimoResponse.from(obter(id), LocalDate.now(clock));
    }

    @Transactional
    public EmprestimoResponse registrar(EmprestimoRequest req) {
        Set<Long> unicos = new HashSet<>(req.livrosIds());
        if (unicos.size() != req.livrosIds().size()) {
            throw new RegraNegocioException("Não é permitido incluir dois exemplares do mesmo título no mesmo empréstimo.");
        }

        Usuario usuario = usuarioService.obter(req.usuarioId());
        LocalDate hoje = LocalDate.now(clock);
        RegraEmprestimo regra = validarLeitor(usuario, req.livrosIds().size(), hoje);

        LocalDate dataPrevista = calculadora.somarDiasUteis(hoje, regra.getPrazoDias());

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(usuario);
        emprestimo.setDataEmprestimo(LocalDateTime.now(clock));
        emprestimo.setDataDevolucaoPrevista(dataPrevista);
        emprestimo.setBibliotecarioResponsavel(autenticado.nome());

        for (Long livroId : req.livrosIds()) {
            Livro livro = livroService.obter(livroId);
            validarLivroParaLeitor(livro, usuario);
            livro.retirarExemplar();
            reservaRepository.findFirstByLivroCodigoAndUsuarioCodigoUsuarioAndStatus(
                    livroId, usuario.getCodigoUsuario(), StatusReserva.ATIVA)
                    .ifPresent(Reserva::atender);
            emprestimo.adicionarItem(new ItemEmprestimo(livro, dataPrevista));
        }

        return EmprestimoResponse.from(emprestimoRepository.save(emprestimo), hoje);
    }

    @Transactional(readOnly = true)
    public byte[] gerarComprovantePdf(Long id) {
        Emprestimo e = obter(id);
        return pdfGenerator.gerar(e, LocalDateTime.now(clock));
    }

    Emprestimo obter(Long id) {
        return emprestimoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Empréstimo", id));
    }

    private RegraEmprestimo validarLeitor(Usuario usuario, int qtdSolicitada, LocalDate hoje) {
        if (!usuario.isAtivo()) {
            throw new RegraNegocioException("Leitor com cadastro inativo não pode realizar empréstimos.");
        }
        if (bloqueioRepository.existeBloqueioVigente(usuario.getCodigoUsuario(), hoje)) {
            throw new RegraNegocioException("Leitor possui bloqueio vigente. Empréstimo não permitido.");
        }
        long atrasados = itemRepository.contarAtrasadosPorUsuario(usuario.getCodigoUsuario(), hoje);
        if (atrasados > 0) {
            throw new RegraNegocioException("Leitor possui empréstimo em atraso. Regularize a devolução primeiro.");
        }
        BigDecimal multas = itemRepository.somarMultasPendentesPorUsuario(usuario.getCodigoUsuario());
        if (multas.signum() > 0) {
            throw new RegraNegocioException("Leitor possui multa pendente de R$ " + multas + ". Quite antes de emprestar.");
        }
        RegraEmprestimo regra = regraService.regraAtiva(usuario.getTipoUsuario());
        long ativos = itemRepository.contarPorUsuarioEStatus(usuario.getCodigoUsuario(), StatusItemEmprestimo.EMPRESTADO);
        if (ativos + qtdSolicitada > regra.getLimiteEmprestimos()) {
            throw new RegraNegocioException(String.format(
                    "Limite excedido para %s: máximo de %d livros simultâneos (%d já emprestados).",
                    usuario.getTipoUsuario(), regra.getLimiteEmprestimos(), ativos));
        }
        return regra;
    }

    private void validarLivroParaLeitor(Livro livro, Usuario usuario) {
        if (itemRepository.usuarioEstaComLivro(usuario.getCodigoUsuario(), livro.getCodigo())) {
            throw new RegraNegocioException("O leitor já está com \"" + livro.getTitulo() + "\" emprestado.");
        }
        boolean leitorTemReserva = reservaRepository.existsByLivroCodigoAndUsuarioCodigoUsuarioAndStatus(
                livro.getCodigo(), usuario.getCodigoUsuario(), StatusReserva.ATIVA);
        if (!leitorTemReserva) {
            long reservasDeOutros = reservaRepository.countByLivroCodigoAndStatusAndUsuarioCodigoUsuarioNot(
                    livro.getCodigo(), StatusReserva.ATIVA, usuario.getCodigoUsuario());
            if (livro.getExemplaresDisponiveis() <= reservasDeOutros) {
                throw new RegraNegocioException(
                        "Os exemplares disponíveis de \"" + livro.getTitulo() + "\" estão reservados na fila de espera.");
            }
        }
    }
}
