package br.com.hospital.gestaoleitosapi.domain.dtos;

import br.com.hospital.gestaoleitosapi.domain.enumeration.Status;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LeitoPacienteResponse")
public record LeitoPacienteResponseDTO(
    String cpfPaciente,
    String nomePaciente,
    String codigoLeito,
    String descricaoLeito,
    Status status
) {
}
