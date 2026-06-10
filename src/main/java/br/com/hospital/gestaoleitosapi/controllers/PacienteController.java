package br.com.hospital.gestaoleitosapi.controllers;

import br.com.hospital.gestaoleitosapi.domain.dtos.LeitoPacienteResponseDTO;
import br.com.hospital.gestaoleitosapi.domain.dtos.TransferirPacienteRequestDTO;
import br.com.hospital.gestaoleitosapi.services.OcupacaoLeitoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pacientes")
@RequiredArgsConstructor
@Tag(name = "Pacientes", description = "Operações relacionadas a pacientes.")
public class PacienteController {

    private final OcupacaoLeitoService ocupacaoLeitoService;

    @GetMapping(value = "/{cpfPaciente}/leito", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Buscar leito do paciente", description = "Consulta o leito atualmente ocupado por um paciente.")
    public ResponseEntity<LeitoPacienteResponseDTO> buscarLeitoDoPaciente(
            @Parameter(description = "CPF do paciente.", example = "<CPF_PACIENTE>")
            @PathVariable
            String cpfPaciente
    ) {
        return ResponseEntity.ok(ocupacaoLeitoService.buscarLeitoDoPaciente(cpfPaciente));
    }

    @PutMapping(value = "/{cpfPaciente}/leito", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Transferir paciente", description = "Transfere um paciente para outro leito disponível.")
    public ResponseEntity<Void> transferirPaciente(
            @Parameter(description = "CPF do paciente.", example = "<CPF_PACIENTE>")
            @PathVariable
            String cpfPaciente,

            @Valid
            @RequestBody
            TransferirPacienteRequestDTO request
    ) {
        ocupacaoLeitoService.transferirPaciente(cpfPaciente, request.codigoLeitoDestino());
        return ResponseEntity.noContent().build();
    }
}
