package org.iftm.modelo_api_rest.dto;

import java.time.Instant;

import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;

import jakarta.validation.constraints.NotBlank;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank(message = "Informe o login") String login,
            @NotBlank(message = "Informe a senha") String senha) {
    }

    public record UsuarioLogado(Long codigo, String nome, String login, TipoUsuario perfil) {
    }

    public record TokenResponse(String token, String tipo, Instant expiraEm, UsuarioLogado usuario) {
    }
}
