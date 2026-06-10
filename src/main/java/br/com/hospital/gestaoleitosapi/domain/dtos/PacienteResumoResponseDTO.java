package br.com.hospital.gestaoleitosapi.domain.dtos;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "PacienteResumoResponse")
public record PacienteResumoResponseDTO(
    String cpf,
    String nome
) {
}
