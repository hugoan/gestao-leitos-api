package br.com.hospital.gestaoleitosapi.helpers;

import br.com.hospital.gestaoleitosapi.domain.enumeration.ErrorCode;
import br.com.hospital.gestaoleitosapi.exceptions.NegocioException;
import br.com.hospital.gestaoleitosapi.exceptions.RecursoNaoEncontradoException;
import org.springframework.stereotype.Component;

@Component
public class ExceptionHelper {

    public NegocioException negocio(ErrorCode errorCode, Object... args) {
        return new NegocioException(errorCode, args);
    }

    public RecursoNaoEncontradoException recursoNaoEncontrado(ErrorCode errorCode, Object... args) {
        return new RecursoNaoEncontradoException(errorCode, args);
    }

    public NegocioException negocioComCausa(Throwable cause, ErrorCode errorCode, Object... args) {
        return new NegocioException(errorCode, cause, args);
    }

    public RecursoNaoEncontradoException recursoNaoEncontradoComCausa(
            Throwable cause,
            ErrorCode errorCode,
            Object... args
    ) {
        return new RecursoNaoEncontradoException(errorCode, cause, args);
    }
}