package org.iftm.modelo_api_rest.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmprestimoRequest(
        @NotNull(message = "Informe o leitor")
        Long usuarioId,

        @NotEmpty(message = "Selecione ao menos um livro")
        @Size(max = 10, message = "No máximo 10 livros por operação")
        List<@NotNull Long> livrosIds) {
}
