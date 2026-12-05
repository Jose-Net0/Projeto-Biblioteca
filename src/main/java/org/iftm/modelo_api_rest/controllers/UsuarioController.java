package org.iftm.modelo_api_rest.controllers;

import java.net.URI;

import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.dto.UsuarioRequest;
import org.iftm.modelo_api_rest.dto.UsuarioResponse;
import org.iftm.modelo_api_rest.dto.UsuarioSituacaoResponse;
import org.iftm.modelo_api_rest.entities.enums.StatusUsuario;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;
import org.iftm.modelo_api_rest.services.UsuarioService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuários")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public PageResponse<UsuarioResponse> buscar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) TipoUsuario tipo,
            @RequestParam(required = false) StatusUsuario status,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "12") int tamanho) {
        return usuarioService.buscar(busca, tipo, status,
                PageRequest.of(pagina, Math.min(tamanho, 100), Sort.by("nome")));
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscarPorId(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    @GetMapping("/{id}/situacao")
    public UsuarioSituacaoResponse situacao(@PathVariable Long id) {
        return usuarioService.situacao(id);
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@Valid @RequestBody UsuarioRequest req) {
        UsuarioResponse salvo = usuarioService.cadastrar(req);
        return ResponseEntity.created(URI.create("/api/usuarios/" + salvo.codigoUsuario())).body(salvo);
    }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id, @Valid @RequestBody UsuarioRequest req) {
        return usuarioService.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
