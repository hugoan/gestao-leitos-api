package br.com.hospital.gestaoleitosapi.exceptions;

import br.com.hospital.gestaoleitosapi.domain.enumeration.ErrorCode;

public class NegocioException extends ApiException {

    public NegocioException(ErrorCode errorCode, Object... args) {
        super(errorCode, args);
    }
}
