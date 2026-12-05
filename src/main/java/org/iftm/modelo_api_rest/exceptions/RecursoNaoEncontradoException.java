package org.iftm.modelo_api_rest.exceptions;

/** Lançada quando um recurso solicitado não existe (HTTP 404). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Object id) {
        super(recurso + " não encontrado(a) com código " + id + ".");
    }
}
