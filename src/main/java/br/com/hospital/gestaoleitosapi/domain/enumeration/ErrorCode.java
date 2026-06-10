package br.com.hospital.gestaoleitosapi.domain.enumeration;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    CAMPOS_INVALIDOS("campos.invalidos", HttpStatus.BAD_REQUEST),

    LEITO_NAO_ENCONTRADO("leito.nao.encontrado", HttpStatus.NOT_FOUND),
    PACIENTE_NAO_ENCONTRADO("paciente.nao.encontrado", HttpStatus.NOT_FOUND),
    PACIENTE_SEM_LEITO_ATIVO("paciente.sem.leito.ativo", HttpStatus.NOT_FOUND),

    LEITO_JA_OCUPADO("leito.ja.ocupado", HttpStatus.CONFLICT),
    PACIENTE_JA_OCUPA_LEITO("paciente.ja.ocupa.leito", HttpStatus.CONFLICT),
    LEITO_DESTINO_OCUPADO("leito.destino.ocupado", HttpStatus.CONFLICT);

    private final String messageKey;
    private final HttpStatus httpStatus;
}
