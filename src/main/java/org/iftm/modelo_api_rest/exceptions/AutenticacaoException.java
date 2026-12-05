package org.iftm.modelo_api_rest.exceptions;

/** Falha de autenticação no login (HTTP 401). */
public class AutenticacaoException extends RuntimeException {

    public AutenticacaoException(String mensagem) {
        super(mensagem);
    }
}
