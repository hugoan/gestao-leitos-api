package br.com.hospital.gestaoleitosapi.domain.dtos;

import br.com.hospital.gestaoleitosapi.domain.enumeration.Status;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "StatusLeitoResponse")
public record StatusLeitoResponseDTO(
    String codigoLeito,
    String descricaoLeito,
    Status status,
    PacienteResumoResponseDTO paciente
) {
}
