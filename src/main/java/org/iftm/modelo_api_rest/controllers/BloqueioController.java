package org.iftm.modelo_api_rest.controllers;

import java.net.URI;
import java.util.List;

import org.iftm.modelo_api_rest.dto.BloqueioDtos.BloqueioRequest;
import org.iftm.modelo_api_rest.dto.BloqueioDtos.BloqueioResponse;
import org.iftm.modelo_api_rest.services.BloqueioService;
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
@RequestMapping("/api/bloqueios")
@Tag(name = "Bloqueios de Usuários")
public class BloqueioController {

    private final BloqueioService bloqueioService;

    public BloqueioController(BloqueioService bloqueioService) {
        this.bloqueioService = bloqueioService;
    }

    @GetMapping
    public List<BloqueioResponse> listar(@RequestParam(defaultValue = "false") boolean apenasVigentes) {
        return bloqueioService.listar(apenasVigentes);
    }

    @PostMapping
    public ResponseEntity<BloqueioResponse> criar(@Valid @RequestBody BloqueioRequest req) {
        BloqueioResponse salvo = bloqueioService.criar(req);
        return ResponseEntity.created(URI.create("/api/bloqueios/" + salvo.codigoBloqueio())).body(salvo);
    }

    @PostMapping("/{id}/revogacao")
    public BloqueioResponse revogar(@PathVariable Long id) {
        return bloqueioService.revogar(id);
    }
}
