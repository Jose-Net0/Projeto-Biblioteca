package org.iftm.modelo_api_rest.dto;

import org.iftm.modelo_api_rest.entities.Livro;
import org.iftm.modelo_api_rest.entities.enums.StatusLivro;

public record LivroResponse(
        Long codigo,
        String isbn,
        String titulo,
        String autor,
        String categoria,
        String editora,
        Integer anoPublicacao,
        int quantidadeExemplares,
        int exemplaresDisponiveis,
        StatusLivro status) {

    public static LivroResponse from(Livro l) {
        return new LivroResponse(l.getCodigo(), l.getIsbn(), l.getTitulo(), l.getAutor(), l.getCategoria(),
                l.getEditora(), l.getAnoPublicacao(), l.getQuantidadeExemplares(), l.getExemplaresDisponiveis(),
                l.getStatus());
    }
}
