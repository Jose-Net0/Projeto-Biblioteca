package org.iftm.modelo_api_rest.dto;

import java.time.LocalDate;

import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.entities.enums.StatusUsuario;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;

/** Representação pública do usuário (nunca expõe senha nem dados de controle de login). */
public record UsuarioResponse(
        Long codigoUsuario,
        String nome,
        String cpf,
        String matricula,
        String email,
        TipoUsuario tipoUsuario,
        String telefone,
        String endereco,
        StatusUsuario status,
        String login,
        LocalDate dataCadastro) {

    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getCodigoUsuario(), u.getNome(), u.getCpf(), u.getMatricula(), u.getEmail(),
                u.getTipoUsuario(), u.getTelefone(), u.getEndereco(), u.getStatus(), u.getLogin(),
                u.getDataCadastro());
    }
}
