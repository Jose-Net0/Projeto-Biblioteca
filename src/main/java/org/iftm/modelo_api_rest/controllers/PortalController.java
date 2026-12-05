package org.iftm.modelo_api_rest.controllers;

import java.math.BigDecimal;
import java.net.URI;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.iftm.modelo_api_rest.dto.ItemEmprestimoResponse;
import org.iftm.modelo_api_rest.dto.PortalDtos.PainelLeitorResponse;
import org.iftm.modelo_api_rest.dto.ReservaDtos.ReservaPortalRequest;
import org.iftm.modelo_api_rest.dto.ReservaDtos.ReservaRequest;
import org.iftm.modelo_api_rest.dto.ReservaDtos.ReservaResponse;
import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.iftm.modelo_api_rest.security.UsuarioAutenticado;
import org.iftm.modelo_api_rest.services.ReservaService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Endpoints exclusivos da área pessoal do Aluno/Leitor (Diagrama de Casos de Uso pág. 9 + RF11):
 * acompanhar empréstimos ativos, multas pendentes, notificações de prazo e reservas.
 */
@RestController
@RequestMapping("/api/portal")
@Tag(name = "Portal do Aluno / Leitor")
public class PortalController {

    private final ItemEmprestimoRepository itemRepository;
    private final BloqueioRepository bloqueioRepository;
    private final ReservaService reservaService;
    private final UsuarioAutenticado autenticado;
    private final Clock clock;

    public PortalController(ItemEmprestimoRepository itemRepository,
                            BloqueioRepository bloqueioRepository,
                            ReservaService reservaService,
                            UsuarioAutenticado autenticado,
                            Clock clock) {
        this.itemRepository = itemRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.reservaService = reservaService;
        this.autenticado = autenticado;
        this.clock = clock;
    }

    @GetMapping("/painel")
    public PainelLeitorResponse painel() {
        Long uid = autenticado.id();
        LocalDate hoje = LocalDate.now(clock);

        List<ItemEmprestimoResponse> ativos = itemRepository
                .buscar(StatusItemEmprestimo.EMPRESTADO, false, false, uid, null, hoje,
                        PageRequest.of(0, 15, Sort.by("dataDevolucaoPrevista")))
                .getContent().stream()
                .map(i -> ItemEmprestimoResponse.from(i, hoje))
                .toList();

        List<ItemEmprestimoResponse> devolvidos = itemRepository
                .buscar(StatusItemEmprestimo.DEVOLVIDO, false, false, uid, null, hoje,
                        PageRequest.of(0, 15, Sort.by(Sort.Direction.DESC, "dataDevolucaoReal")))
                .getContent().stream()
                .map(i -> ItemEmprestimoResponse.from(i, hoje))
                .toList();

        // RF11: notificações de prazos próximos de devolução (até 2 dias) ou já vencidos
        List<String> notificacoes = new ArrayList<>();
        for (ItemEmprestimoResponse item : ativos) {
            long diasRestantes = ChronoUnit.DAYS.between(hoje, item.dataDevolucaoPrevista());
            if (diasRestantes < 0) {
                notificacoes.add("Atenção: \"" + item.livroTitulo() + "\" está atrasado há " + (-diasRestantes) + " dia(s).");
            } else if (diasRestantes == 0) {
                notificacoes.add("Prazo vence hoje: devolva \"" + item.livroTitulo() + "\" até o fim do expediente.");
            } else if (diasRestantes <= 2) {
                notificacoes.add("Prazo próximo: \"" + item.livroTitulo() + "\" vence em " + diasRestantes + " dia(s).");
            }
        }

        BigDecimal multas = itemRepository.somarMultasPendentesPorUsuario(uid);
        boolean bloqueado = bloqueioRepository.existeBloqueioVigente(uid, hoje);
        List<ReservaResponse> reservas = reservaService.listarPorUsuario(uid);

        return new PainelLeitorResponse(multas, bloqueado, notificacoes, ativos, devolvidos, reservas);
    }

    @PostMapping("/reservas")
    public ResponseEntity<ReservaResponse> reservar(@Valid @RequestBody ReservaPortalRequest req) {
        ReservaResponse salvo = reservaService.criar(new ReservaRequest(autenticado.id(), req.livroId()));
        return ResponseEntity.created(URI.create("/api/reservas/" + salvo.codigoReserva())).body(salvo);
    }

    @PostMapping("/reservas/{id}/cancelamento")
    public ReservaResponse cancelarReserva(@PathVariable Long id) {
        return reservaService.cancelar(id, autenticado.id());
    }
}
