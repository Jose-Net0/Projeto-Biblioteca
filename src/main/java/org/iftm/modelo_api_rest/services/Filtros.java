package org.iftm.modelo_api_rest.services;

import java.util.Locale;

/** Utilitários para normalizar filtros de busca recebidos da API. */
final class Filtros {

    private Filtros() {
    }

    static String vazioParaNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    /** Converte o termo digitado em padrão LIKE ("%termo%") em minúsculas, ou nulo se vazio. */
    static String like(String termo) {
        String limpo = vazioParaNulo(termo);
        return limpo == null ? null : "%" + limpo.toLowerCase(Locale.ROOT) + "%";
    }
}
