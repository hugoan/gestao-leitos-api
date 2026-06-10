package br.com.hospital.gestaoleitosapi.domain.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "OcuparLeitoRequest")
public record OcuparLeitoRequestDTO(
    @NotBlank(message = "{paciente.cpf.obrigatorio}")
    String cpfPaciente
) {
}

