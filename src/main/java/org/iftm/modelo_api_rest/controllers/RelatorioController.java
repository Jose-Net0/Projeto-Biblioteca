package org.iftm.modelo_api_rest.controllers;

import java.time.LocalDate;

import org.iftm.modelo_api_rest.services.RelatorioService;
import org.iftm.modelo_api_rest.services.RelatorioService.RelatorioDados;
import org.iftm.modelo_api_rest.services.RelatorioService.TipoRelatorio;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/relatorios")
@Tag(name = "UC008 - Relatórios Gerenciais")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping
    public RelatorioDados preVisualizar(
            @RequestParam TipoRelatorio tipo,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim) {
        return relatorioService.gerarDados(tipo, inicio, fim);
    }

    @GetMapping(value = "/exportar.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> exportarPdf(
            @RequestParam TipoRelatorio tipo,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim) {
        byte[] bytes = relatorioService.exportarPdf(tipo, inicio, fim);
        HttpHeaders h = new HttpHeaders();
        h.setContentDisposition(ContentDisposition.inline()
                .filename("relatorio-" + tipo.name().toLowerCase() + ".pdf").build());
        return ResponseEntity.ok().headers(h).contentType(MediaType.APPLICATION_PDF).body(bytes);
    }

    @GetMapping("/exportar.xls")
    public ResponseEntity<byte[]> exportarExcel(
            @RequestParam TipoRelatorio tipo,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fim) {
        byte[] bytes = relatorioService.exportarExcel(tipo, inicio, fim);
        HttpHeaders h = new HttpHeaders();
        h.setContentDisposition(ContentDisposition.attachment()
                .filename("relatorio-" + tipo.name().toLowerCase() + ".xls").build());
        return ResponseEntity.ok().headers(h)
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(bytes);
    }
}
