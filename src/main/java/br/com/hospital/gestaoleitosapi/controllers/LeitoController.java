package br.com.hospital.gestaoleitosapi.controllers;

import br.com.hospital.gestaoleitosapi.domain.dtos.LeitoResponseDTO;
import br.com.hospital.gestaoleitosapi.domain.dtos.OcuparLeitoRequestDTO;
import br.com.hospital.gestaoleitosapi.domain.dtos.StatusLeitoResponseDTO;
import br.com.hospital.gestaoleitosapi.services.OcupacaoLeitoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/leitos")
@Tag(name = "Leitos", description = "Operações relacionadas à gestão de leitos.")
public class LeitoController {

    private final OcupacaoLeitoService ocupacaoLeitoService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Listar leitos", description = "Lista todos os leitos com seus respectivos status.")
    public ResponseEntity<List<LeitoResponseDTO>> listarLeitos() {
        return ResponseEntity.ok(ocupacaoLeitoService.listarLeitos());
    }

    @PutMapping(value = "/{codigoLeito}/paciente", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Ocupar leito", description = "Vincula um paciente a um leito disponível.")
    public ResponseEntity<Void> ocuparLeito(@Parameter(description = "Código do leito.", example = "<CODIGO_DO_LEITO>")
            @PathVariable
            String codigoLeito,

            @Valid
            @RequestBody
            OcuparLeitoRequestDTO request
    ) {
        ocupacaoLeitoService.ocuparLeito(codigoLeito, request.cpfPaciente());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{codigoLeito}/paciente")
    @Operation(summary = "Desocupar leito", description = "Remove a ocupação ativa de um leito.")
    public ResponseEntity<Void> desocuparLeito(
            @Parameter(description = "Código do leito.", example = "<CODIGO_DO_LEITO>")
            @PathVariable
            String codigoLeito
    ) {
        ocupacaoLeitoService.desocuparLeito(codigoLeito);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/{codigoLeito}/status", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Consultar status do leito", description = "Consulta o status atual de ocupação de um leito.")
    public ResponseEntity<StatusLeitoResponseDTO> consultarStatusLeito(
            @Parameter(description = "Código do leito.", example = "<CODIGO_DO_LEITO>")
            @PathVariable
            String codigoLeito
    ) {
        return ResponseEntity.ok(ocupacaoLeitoService.consultarStatusLeito(codigoLeito));
    }
}