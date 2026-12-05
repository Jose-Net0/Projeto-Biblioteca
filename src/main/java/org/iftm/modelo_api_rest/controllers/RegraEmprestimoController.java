package org.iftm.modelo_api_rest.controllers;

import java.util.List;

import org.iftm.modelo_api_rest.dto.RegraEmprestimoDtos.RegraEmprestimoRequest;
import org.iftm.modelo_api_rest.dto.RegraEmprestimoDtos.RegraEmprestimoResponse;
import org.iftm.modelo_api_rest.services.RegraEmprestimoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/regras")
@Tag(name = "Regras de Empréstimo")
public class RegraEmprestimoController {

    private final RegraEmprestimoService regraService;

    public RegraEmprestimoController(RegraEmprestimoService regraService) {
        this.regraService = regraService;
    }

    @GetMapping
    public List<RegraEmprestimoResponse> listar() {
        return regraService.listar();
    }

    @PutMapping("/{id}")
    public RegraEmprestimoResponse atualizar(@PathVariable Long id, @Valid @RequestBody RegraEmprestimoRequest req) {
        return regraService.atualizar(id, req);
    }
}
