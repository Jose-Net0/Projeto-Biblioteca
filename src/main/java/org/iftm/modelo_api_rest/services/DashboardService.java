package org.iftm.modelo_api_rest.services;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.iftm.modelo_api_rest.dto.DashboardResponse;
import org.iftm.modelo_api_rest.dto.EmprestimoResponse;
import org.iftm.modelo_api_rest.dto.ItemEmprestimoResponse;
import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.StatusReserva;
import org.iftm.modelo_api_rest.entities.enums.StatusUsuario;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.EmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.LivroRepository;
import org.iftm.modelo_api_rest.repositories.ReservaRepository;
import org.iftm.modelo_api_rest.repositories.UsuarioRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private static final List<TipoUsuario> PERFIS_LEITORES = List.of(
            TipoUsuario.ALUNO, TipoUsuario.PROFESSOR, TipoUsuario.COORDENADOR);

    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final ItemEmprestimoRepository itemRepository;
    private final ReservaRepository reservaRepository;
    private final BloqueioRepository bloqueioRepository;
    private final Clock clock;

    public DashboardService(LivroRepository livroRepository,
                            UsuarioRepository usuarioRepository,
                            EmprestimoRepository emprestimoRepository,
                            ItemEmprestimoRepository itemRepository,
                            ReservaRepository reservaRepository,
                            BloqueioRepository bloqueioRepository,
                            Clock clock) {
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.itemRepository = itemRepository;
        this.reservaRepository = reservaRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public DashboardResponse carregar() {
        LocalDate hoje = LocalDate.now(clock);

        var atrasados = itemRepository.listarAtrasados(hoje, PageRequest.of(0, 6)).stream()
                .map(i -> ItemEmprestimoResponse.from(i, hoje))
                .toList();

        var recentes = emprestimoRepository
                .buscar(null, null, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "dataEmprestimo")))
                .getContent().stream()
                .map(e -> EmprestimoResponse.from(e, hoje))
                .toList();

        return new DashboardResponse(
                livroRepository.count(),
                livroRepository.somarExemplares(),
                livroRepository.somarExemplaresDisponiveis(),
                usuarioRepository.countByStatusAndTipoUsuarioIn(StatusUsuario.ATIVO, PERFIS_LEITORES),
                itemRepository.countByStatus(StatusItemEmprestimo.EMPRESTADO),
                itemRepository.contarAtrasados(hoje),
                reservaRepository.countByStatus(StatusReserva.ATIVA),
                bloqueioRepository.contarVigentes(hoje),
                itemRepository.somarMultasPendentes(),
                atrasados,
                recentes);
    }
}
