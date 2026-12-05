package org.iftm.modelo_api_rest.controllers;

import org.iftm.modelo_api_rest.dto.AuthDtos.LoginRequest;
import org.iftm.modelo_api_rest.dto.AuthDtos.TokenResponse;
import org.iftm.modelo_api_rest.dto.AuthDtos.UsuarioLogado;
import org.iftm.modelo_api_rest.security.AuthService;
import org.iftm.modelo_api_rest.security.UsuarioAutenticado;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "UC001 - Autenticação")
public class AuthController {

    private final AuthService authService;
    private final UsuarioAutenticado autenticado;

    public AuthController(AuthService authService, UsuarioAutenticado autenticado) {
        this.authService = authService;
        this.autenticado = autenticado;
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UsuarioLogado me() {
        return authService.usuarioAtual(autenticado.id());
    }
}
