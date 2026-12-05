package org.iftm.modelo_api_rest.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.iftm.modelo_api_rest.dto.BloqueioDtos.BloqueioRequest;
import org.iftm.modelo_api_rest.dto.BloqueioDtos.BloqueioResponse;
import org.iftm.modelo_api_rest.entities.Bloqueio;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.exceptions.RecursoNaoEncontradoException;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC005 — Bloquear Usuário:
 * impede duplicidade de bloqueio vigente (Fluxo 4a) e só permite desbloquear
 * após regularização de atrasos e multas (RN03).
 */
@Service
public class BloqueioService {

    private final BloqueioRepository bloqueioRepository;
    private final ItemEmprestimoRepository itemRepository;
    private final UsuarioService usuarioService;
    private final Clock clock;

    public BloqueioService(BloqueioRepository bloqueioRepository,
                           ItemEmprestimoRepository itemRepository,
                           UsuarioService usuarioService,
                           Clock clock) {
        this.bloqueioRepository = bloqueioRepository;
        this.itemRepository = itemRepository;
        this.usuarioService = usuarioService;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<BloqueioResponse> listar(boolean apenasVigentes) {
        LocalDate hoje = LocalDate.now(clock);
        List<Bloqueio> lista = apenasVigentes
                ? bloqueioRepository.listarVigentes(hoje)
                : bloqueioRepository.listarTodos();
        return lista.stream().map(b -> BloqueioResponse.from(b, hoje)).toList();
    }

    @Transactional
    public BloqueioResponse criar(BloqueioRequest req) {
        Usuario usuario = usuarioService.obter(req.usuarioId());
        LocalDate hoje = LocalDate.now(clock);
        if (bloqueioRepository.existeBloqueioVigente(usuario.getCodigoUsuario(), hoje)) {
            throw new RegraNegocioException("O usuário já se encontra bloqueado.");
        }
        LocalDate inicio = req.dataInicio() != null ? req.dataInicio() : hoje;
        if (req.dataFim() != null && req.dataFim().isBefore(inicio)) {
            throw new RegraNegocioException("A data final do bloqueio não pode ser anterior à data inicial.");
        }
        Bloqueio b = new Bloqueio();
        b.setUsuario(usuario);
        b.setMotivo(req.motivo().trim());
        b.setDataInicio(inicio);
        b.setDataFim(req.dataFim());
        return BloqueioResponse.from(bloqueioRepository.save(b), hoje);
    }

    @Transactional
    public BloqueioResponse revogar(Long id) {
        Bloqueio b = bloqueioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Bloqueio", id));
        LocalDate hoje = LocalDate.now(clock);
        Long usuarioId = b.getUsuario().getCodigoUsuario();
        long atrasados = itemRepository.contarAtrasadosPorUsuario(usuarioId, hoje);
        BigDecimal multas = itemRepository.somarMultasPendentesPorUsuario(usuarioId);
        if (atrasados > 0 || multas.signum() > 0) {
            throw new RegraNegocioException(
                    "O desbloqueio só pode ocorrer após a regularização das pendências (atrasos ou multas abertas).");
        }
        b.revogar();
        return BloqueioResponse.from(b, hoje);
    }
}
