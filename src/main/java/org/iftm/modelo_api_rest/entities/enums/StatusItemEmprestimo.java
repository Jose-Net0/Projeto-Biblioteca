package org.iftm.modelo_api_rest.entities.enums;

/**
 * Situação persistida de um item emprestado.
 * O "atraso" não é persistido: é calculado comparando a data prevista com a data atual.
 */
public enum StatusItemEmprestimo {
    EMPRESTADO,
    DEVOLVIDO
}
