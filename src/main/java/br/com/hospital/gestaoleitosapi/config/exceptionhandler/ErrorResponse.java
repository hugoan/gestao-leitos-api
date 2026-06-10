package br.com.hospital.gestaoleitosapi.config.exceptionhandler;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class ErrorResponse {

    private String code;
    private String description;
    private Map<String, String> fields = new HashMap<>();

}
