package com.empresa.crm.comum;

/**
 * Lançada quando um recurso buscado por id não existe. Respondida com 404.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
