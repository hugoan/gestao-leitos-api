package br.com.hospital.gestaoleitosapi.exceptions;

import br.com.hospital.gestaoleitosapi.domain.enumeration.ErrorCode;

public class RecursoNaoEncontradoException extends ApiException {

    public RecursoNaoEncontradoException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}
