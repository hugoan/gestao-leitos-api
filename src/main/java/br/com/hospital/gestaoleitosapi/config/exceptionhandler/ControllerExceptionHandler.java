package br.com.hospital.gestaoleitosapi.config.exceptionhandler;

import br.com.hospital.gestaoleitosapi.domain.enumeration.ErrorCode;
import br.com.hospital.gestaoleitosapi.exceptions.ApiException;
import br.com.hospital.gestaoleitosapi.helpers.MessageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RequiredArgsConstructor
@RestControllerAdvice
public class ControllerExceptionHandler extends ResponseEntityExceptionHandler {

    private final MessageHelper messageHelper;

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
        ErrorCode errorCode = ex.getErrorCode();

        ErrorResponse body = new ErrorResponse();
        body.setCode(errorCode.name());
        body.setDescription(messageHelper.getMessage(errorCode.getMessageKey(), ex.getArgs()));

        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(body);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {
        ErrorCode errorCode = ErrorCode.CAMPOS_INVALIDOS;

        ErrorResponse body = new ErrorResponse();
        body.setCode(errorCode.name());
        body.setDescription(messageHelper.getMessage(errorCode.getMessageKey()));

        ex.getBindingResult().getAllErrors().forEach(error -> {
            if (error instanceof FieldError fieldError) {
                body.getFields().put(fieldError.getField(), messageHelper.getMessage(error));
            } else {
                body.getFields().put(error.getObjectName(), resolveMessage(error));
            }
        });

        return handleExceptionInternal(ex, body, headers, errorCode.getHttpStatus(), request);
    }

    private String resolveMessage(MessageSourceResolvable resolvable) {
        return messageHelper.getMessage(resolvable);
    }
}
