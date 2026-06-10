package br.com.hospital.gestaoleitosapi.domain.dtos;

import br.com.hospital.gestaoleitosapi.domain.enumeration.Status;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "LeitoResponse")
public record LeitoResponseDTO(
    String codigo,
    String descricao,
    Status status,
    PacienteResumoResponseDTO paciente
) {
}
