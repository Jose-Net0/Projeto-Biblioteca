package org.iftm.modelo_api_rest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LivroRequest(
        @Size(max = 20, message = "ISBN deve ter no máximo 20 caracteres")
        String isbn,

        @NotBlank(message = "Título é obrigatório")
        @Size(max = 200, message = "Título deve ter no máximo 200 caracteres")
        String titulo,

        @NotBlank(message = "Autor é obrigatório")
        @Size(max = 150, message = "Autor deve ter no máximo 150 caracteres")
        String autor,

        @Size(max = 80) String categoria,
        @Size(max = 100) String editora,

        @Min(value = 0, message = "Ano de publicação inválido")
        @Max(value = 2100, message = "Ano de publicação inválido")
        Integer anoPublicacao,

        @NotNull(message = "Quantidade de exemplares é obrigatória")
        @Min(value = 1, message = "O livro deve ter pelo menos 1 exemplar")
        @Max(value = 999, message = "Quantidade de exemplares muito alta")
        Integer quantidadeExemplares,

        Boolean emManutencao) {
}
