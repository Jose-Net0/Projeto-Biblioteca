package org.iftm.modelo_api_rest.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.dto.ReservaDtos.ReservaRequest;
import org.iftm.modelo_api_rest.dto.ReservaDtos.ReservaResponse;
import org.iftm.modelo_api_rest.entities.Livro;
import org.iftm.modelo_api_rest.entities.Reserva;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.entities.enums.StatusReserva;
import org.iftm.modelo_api_rest.exceptions.RecursoNaoEncontradoException;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.ReservaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC009 — Reservar Livro:
 * limita a 3 reservas ativas por usuário (RN01), impede reservar livro disponível (Fluxo 2.1.1)
 * e informa a posição do leitor na fila de espera (Passo 5).
 */
@Service
public class ReservaService {

    public static final int LIMITE_RESERVAS_ATIVAS = 3;

    private final ReservaRepository reservaRepository;
    private final ItemEmprestimoRepository itemRepository;
    private final BloqueioRepository bloqueioRepository;
    private final UsuarioService usuarioService;
    private final LivroService livroService;
    private final Clock clock;

    public ReservaService(ReservaRepository reservaRepository,
                          ItemEmprestimoRepository itemRepository,
                          BloqueioRepository bloqueioRepository,
                          UsuarioService usuarioService,
                          LivroService livroService,
                          Clock clock) {
        this.reservaRepository = reservaRepository;
        this.itemRepository = itemRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.usuarioService = usuarioService;
        this.livroService = livroService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<ReservaResponse> buscar(StatusReserva status, String busca, Pageable pageable) {
        return PageResponse.of(reservaRepository.buscar(status, Filtros.like(busca), pageable), this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<ReservaResponse> listarPorUsuario(Long usuarioId) {
        return reservaRepository.listarPorUsuario(usuarioId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public ReservaResponse criar(ReservaRequest req) {
        Usuario usuario = usuarioService.obter(req.usuarioId());
        Livro livro = livroService.obter(req.livroId());
        LocalDate hoje = LocalDate.now(clock);

        if (!usuario.isAtivo()) {
            throw new RegraNegocioException("Leitor com cadastro inativo não pode fazer reservas.");
        }
        if (bloqueioRepository.existeBloqueioVigente(usuario.getCodigoUsuario(), hoje)) {
            throw new RegraNegocioException("Leitor possui bloqueio vigente e não pode fazer reservas.");
        }
        BigDecimal multas = itemRepository.somarMultasPendentesPorUsuario(usuario.getCodigoUsuario());
        if (multas.signum() > 0) {
            throw new RegraNegocioException("Leitor possui multa pendente e não pode fazer reservas.");
        }
        if (livro.isEmManutencao()) {
            throw new RegraNegocioException("Livro em manutenção não pode ser reservado.");
        }
        long reservasDoLivro = reservaRepository.countByLivroCodigoAndStatus(livro.getCodigo(), StatusReserva.ATIVA);
        if (livro.getExemplaresDisponiveis() > reservasDoLivro) {
            throw new RegraNegocioException(
                    "O livro está disponível — pode ser emprestado diretamente, sem necessidade de reserva.");
        }
        long reservasAtivasDoUsuario = reservaRepository.countByUsuarioCodigoUsuarioAndStatus(
                usuario.getCodigoUsuario(), StatusReserva.ATIVA);
        if (reservasAtivasDoUsuario >= LIMITE_RESERVAS_ATIVAS) {
            throw new RegraNegocioException("Cada usuário pode ter no máximo 3 reservas ativas simultaneamente.");
        }
        if (itemRepository.usuarioEstaComLivro(usuario.getCodigoUsuario(), livro.getCodigo())) {
            throw new RegraNegocioException("O leitor já está com um exemplar deste livro emprestado.");
        }
        if (reservaRepository.existsByLivroCodigoAndUsuarioCodigoUsuarioAndStatus(
                livro.getCodigo(), usuario.getCodigoUsuario(), StatusReserva.ATIVA)) {
            throw new RegraNegocioException("O leitor já possui uma reserva ativa para este livro.");
        }

        Reserva reserva = reservaRepository.save(new Reserva(usuario, livro, LocalDateTime.now(clock)));
        return toResponse(reserva);
    }

    @Transactional
    public ReservaResponse cancelar(Long id, Long exigirUsuarioId) {
        Reserva reserva = reservaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva", id));
        if (exigirUsuarioId != null && !reserva.getUsuario().getCodigoUsuario().equals(exigirUsuarioId)) {
            throw new AccessDeniedException("Você só pode cancelar as suas próprias reservas.");
        }
        if (!reserva.isAtiva()) {
            throw new RegraNegocioException("Apenas reservas ativas podem ser canceladas.");
        }
        reserva.cancelar();
        return toResponse(reserva);
    }

    private ReservaResponse toResponse(Reserva r) {
        Integer posicao = r.isAtiva()
                ? reservaRepository.calcularPosicaoNaFila(r.getLivro().getCodigo(), r.getCodigoReserva())
                : null;
        return ReservaResponse.from(r, posicao);
    }
}
