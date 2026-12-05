package org.iftm.modelo_api_rest.controllers;

import java.net.URI;

import org.iftm.modelo_api_rest.dto.EmprestimoRequest;
import org.iftm.modelo_api_rest.dto.EmprestimoResponse;
import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.services.EmprestimoService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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
@RequestMapping("/api/emprestimos")
@Tag(name = "Empréstimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;

    public EmprestimoController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @GetMapping
    public PageResponse<EmprestimoResponse> buscar(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "12") int tamanho) {
        return emprestimoService.buscar(usuarioId, busca,
                PageRequest.of(pagina, Math.min(tamanho, 100), Sort.by(Sort.Direction.DESC, "dataEmprestimo")));
    }

    @GetMapping("/{id}")
    public EmprestimoResponse buscarPorId(@PathVariable Long id) {
        return emprestimoService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<EmprestimoResponse> registrar(@Valid @RequestBody EmprestimoRequest req) {
        EmprestimoResponse salvo = emprestimoService.registrar(req);
        return ResponseEntity.created(URI.create("/api/emprestimos/" + salvo.codigoEmprestimo())).body(salvo);
    }

    @GetMapping(value = "/{id}/comprovante.pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> comprovantePdf(@PathVariable Long id) {
        byte[] pdf = emprestimoService.gerarComprovantePdf(id);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentDisposition(ContentDisposition.inline()
                .filename("comprovante-emprestimo-" + id + ".pdf").build());
        return ResponseEntity.ok().headers(headers).contentType(MediaType.APPLICATION_PDF).body(pdf);
    }
}
