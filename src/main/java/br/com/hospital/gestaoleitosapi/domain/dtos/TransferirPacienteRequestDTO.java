package br.com.hospital.gestaoleitosapi.domain.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(name = "TransferirPacienteRequest")
public record TransferirPacienteRequestDTO(
    @NotBlank(message = "{leito.codigo.destino.obrigatorio}")
    String codigoLeitoDestino
) {
}