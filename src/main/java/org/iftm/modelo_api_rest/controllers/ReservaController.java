package org.iftm.modelo_api_rest.controllers;

import java.net.URI;

import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.dto.ReservaDtos.ReservaRequest;
import org.iftm.modelo_api_rest.dto.ReservaDtos.ReservaResponse;
import org.iftm.modelo_api_rest.entities.enums.StatusReserva;
import org.iftm.modelo_api_rest.services.ReservaService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reservas")
@Tag(name = "Reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping
    public PageResponse<ReservaResponse> buscar(
            @RequestParam(required = false) StatusReserva status,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "12") int tamanho) {
        return reservaService.buscar(status, busca,
                PageRequest.of(pagina, Math.min(tamanho, 100), Sort.by(Sort.Direction.ASC, "dataReserva")));
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> criar(@Valid @RequestBody ReservaRequest req) {
        ReservaResponse salvo = reservaService.criar(req);
        return ResponseEntity.created(URI.create("/api/reservas/" + salvo.codigoReserva())).body(salvo);
    }

    @PostMapping("/{id}/cancelamento")
    public ReservaResponse cancelar(@PathVariable Long id) {
        return reservaService.cancelar(id, null);
    }
}
