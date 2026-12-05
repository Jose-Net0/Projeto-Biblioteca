package org.iftm.modelo_api_rest.dto;

import org.iftm.modelo_api_rest.entities.enums.StatusUsuario;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dados de cadastro/edição de usuário.
 * {@code login} e {@code senha} só são usados para funcionários (BIBLIOTECARIO/ADMIN).
 */
public record UsuarioRequest(
        @NotBlank(message = "Nome é obrigatório")
        @Size(min = 3, max = 120, message = "Nome deve ter entre 3 e 120 caracteres")
        String nome,

        @NotBlank(message = "CPF é obrigatório")
        @Pattern(regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}|\\d{11}", message = "CPF deve estar no formato 000.000.000-00")
        String cpf,

        @Size(max = 30) String matricula,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        String email,

        @NotNull(message = "Tipo de usuário é obrigatório")
        TipoUsuario tipoUsuario,

        @Size(max = 20) String telefone,
        @Size(max = 200) String endereco,

        StatusUsuario status,

        @Size(max = 50) String login,

        @Size(min = 6, max = 72, message = "Senha deve ter entre 6 e 72 caracteres")
        String senha) {
}
