package org.iftm.modelo_api_rest.controllers;

import org.iftm.modelo_api_rest.dto.ItemEmprestimoResponse;
import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;
import org.iftm.modelo_api_rest.services.ItemEmprestimoService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/itens-emprestimo")
@Tag(name = "Itens Emprestados (Devolução / Renovação / Multa)")
public class ItemEmprestimoController {

    private final ItemEmprestimoService itemService;

    public ItemEmprestimoController(ItemEmprestimoService itemService) {
        this.itemService = itemService;
    }

    @GetMapping
    public PageResponse<ItemEmprestimoResponse> buscar(
            @RequestParam(required = false) StatusItemEmprestimo status,
            @RequestParam(defaultValue = "false") boolean apenasAtrasados,
            @RequestParam(defaultValue = "false") boolean apenasMultas,
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "12") int tamanho) {
        return itemService.buscar(status, apenasAtrasados, apenasMultas, usuarioId, busca,
                PageRequest.of(pagina, Math.min(tamanho, 100), Sort.by("dataDevolucaoPrevista")));
    }

    @PostMapping("/{id}/devolucao")
    public ItemEmprestimoResponse devolver(@PathVariable Long id) {
        return itemService.devolver(id);
    }

    @PostMapping("/{id}/renovacao")
    public ItemEmprestimoResponse renovar(@PathVariable Long id) {
        return itemService.renovar(id);
    }

    @PostMapping("/{id}/quitar-multa")
    public ItemEmprestimoResponse quitarMulta(@PathVariable Long id) {
        return itemService.quitarMulta(id);
    }
}
