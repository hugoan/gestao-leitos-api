package br.com.hospital.gestaoleitosapi.exceptions;

import br.com.hospital.gestaoleitosapi.domain.enumeration.ErrorCode;
import lombok.Getter;

@Getter
public abstract class ApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Object[] args;

    protected ApiException(ErrorCode errorCode, Object... args) {
        this(errorCode, null, args);
    }

    protected ApiException(ErrorCode errorCode, Throwable cause, Object... args) {
        super(errorCode.getMessageKey(), cause);
        this.errorCode = errorCode;
        this.args = args;
    }

    public String getCode() {
        return errorCode.name();
    }
}
