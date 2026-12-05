package org.iftm.modelo_api_rest.dto;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/** Envelope de paginação estável para o frontend (evita serializar o PageImpl do Spring). */
public record PageResponse<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas) {

    public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }
}
