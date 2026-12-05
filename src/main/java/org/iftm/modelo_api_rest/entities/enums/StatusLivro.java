package org.iftm.modelo_api_rest.entities.enums;

/**
 * Situação de um título no acervo.
 * DISPONIVEL / INDISPONIVEL são calculados a partir dos exemplares livres;
 * EM_MANUTENCAO é definido manualmente e impede novos empréstimos.
 */
public enum StatusLivro {
    DISPONIVEL,
    INDISPONIVEL,
    EM_MANUTENCAO
}
