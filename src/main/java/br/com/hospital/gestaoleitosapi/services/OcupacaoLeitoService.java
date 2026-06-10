package br.com.hospital.gestaoleitosapi.services;

import br.com.hospital.gestaoleitosapi.domain.dtos.LeitoPacienteResponseDTO;
import br.com.hospital.gestaoleitosapi.domain.dtos.LeitoResponseDTO;
import br.com.hospital.gestaoleitosapi.domain.dtos.PacienteResumoResponseDTO;
import br.com.hospital.gestaoleitosapi.domain.dtos.StatusLeitoResponseDTO;
import br.com.hospital.gestaoleitosapi.domain.entity.Leito;
import br.com.hospital.gestaoleitosapi.domain.entity.OcupacaoLeito;
import br.com.hospital.gestaoleitosapi.domain.entity.Paciente;
import br.com.hospital.gestaoleitosapi.domain.enumeration.ErrorCode;
import br.com.hospital.gestaoleitosapi.domain.enumeration.Status;
import br.com.hospital.gestaoleitosapi.helpers.ExceptionHelper;
import br.com.hospital.gestaoleitosapi.repositories.LeitoRepository;
import br.com.hospital.gestaoleitosapi.repositories.OcupacaoLeitoRepository;
import br.com.hospital.gestaoleitosapi.repositories.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OcupacaoLeitoService {

    private final LeitoRepository leitoRepository;
    private final PacienteRepository pacienteRepository;
    private final OcupacaoLeitoRepository ocupacaoLeitoRepository;
    private final ExceptionHelper exceptionHelper;

    @Transactional
    public void ocuparLeito(String codigoLeito, String cpfPaciente) {
        Leito leito = buscarLeitoPorCodigo(codigoLeito);
        Paciente paciente = buscarPacientePorCpf(cpfPaciente);

        ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(codigoLeito)
                .ifPresent(ocupacao -> validarLeitoDisponivelParaPaciente(ocupacao, cpfPaciente));

        ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(cpfPaciente)
                .ifPresent(ocupacao -> validarPacienteDisponivelParaLeito(ocupacao, codigoLeito));

        OcupacaoLeito novaOcupacao = new OcupacaoLeito();
        novaOcupacao.setLeito(leito);
        novaOcupacao.setPaciente(paciente);
        novaOcupacao.setDataEntrada(LocalDateTime.now());
        novaOcupacao.setDataSaida(null);

        ocupacaoLeitoRepository.save(novaOcupacao);
    }

    @Transactional
    public void desocuparLeito(String codigoLeito) {
        buscarLeitoPorCodigo(codigoLeito);

        ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(codigoLeito)
                .ifPresent(ocupacao -> {
                    ocupacao.setDataSaida(LocalDateTime.now());
                    ocupacaoLeitoRepository.save(ocupacao);
                });
    }

    @Transactional
    public void transferirPaciente(String cpfPaciente, String codigoLeitoDestino) {
        Paciente paciente = buscarPacientePorCpf(cpfPaciente);
        Leito leitoDestino = buscarLeitoPorCodigo(codigoLeitoDestino);

        OcupacaoLeito ocupacaoAtualDoPaciente = ocupacaoLeitoRepository
                .findByPacienteCpfAndDataSaidaIsNull(cpfPaciente)
                .orElseThrow(() -> recursoNaoEncontrado(ErrorCode.PACIENTE_SEM_LEITO_ATIVO));

        if (ocupacaoAtualDoPaciente.getLeito().getCodigo().equals(codigoLeitoDestino)) {
            return;
        }

        ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(codigoLeitoDestino)
                .ifPresent(ocupacao -> {
                    throw negocio(ErrorCode.LEITO_DESTINO_OCUPADO);
                });

        LocalDateTime agora = LocalDateTime.now();

        ocupacaoAtualDoPaciente.setDataSaida(agora);
        ocupacaoLeitoRepository.save(ocupacaoAtualDoPaciente);

        OcupacaoLeito novaOcupacao = new OcupacaoLeito();
        novaOcupacao.setLeito(leitoDestino);
        novaOcupacao.setPaciente(paciente);
        novaOcupacao.setDataEntrada(agora);
        novaOcupacao.setDataSaida(null);

        ocupacaoLeitoRepository.save(novaOcupacao);
    }

    @Transactional(readOnly = true)
    public LeitoPacienteResponseDTO buscarLeitoDoPaciente(String cpfPaciente) {
        Paciente paciente = buscarPacientePorCpf(cpfPaciente);

        OcupacaoLeito ocupacao = ocupacaoLeitoRepository
                .findByPacienteCpfAndDataSaidaIsNull(cpfPaciente)
                .orElseThrow(() -> recursoNaoEncontrado(ErrorCode.PACIENTE_SEM_LEITO_ATIVO));

        Leito leito = ocupacao.getLeito();

        return new LeitoPacienteResponseDTO(
                paciente.getCpf(),
                paciente.getNome(),
                leito.getCodigo(),
                leito.getDescricao(),
                Status.OCUPADO
        );
    }

    @Transactional(readOnly = true)
    public StatusLeitoResponseDTO consultarStatusLeito(String codigoLeito) {
        Leito leito = buscarLeitoPorCodigo(codigoLeito);

        return ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(codigoLeito)
                .map(ocupacao -> new StatusLeitoResponseDTO(
                        leito.getCodigo(),
                        leito.getDescricao(),
                        Status.OCUPADO,
                        toPacienteResumoResponseDTO(ocupacao.getPaciente())
                ))
                .orElseGet(() -> new StatusLeitoResponseDTO(
                        leito.getCodigo(),
                        leito.getDescricao(),
                        Status.DESOCUPADO,
                        null
                ));
    }

    @Transactional(readOnly = true)
    public List<LeitoResponseDTO> listarLeitos() {
        List<Leito> leitos = leitoRepository.findAll();
        List<OcupacaoLeito> ocupacoesAtivas = ocupacaoLeitoRepository.findByDataSaidaIsNull();

        Map<Long, OcupacaoLeito> ocupacaoPorIdLeito = ocupacoesAtivas.stream()
                .collect(Collectors.toMap(
                        ocupacao -> ocupacao.getLeito().getId(),
                        Function.identity(),
                        (ocupacaoExistente, ocupacaoDuplicada) -> ocupacaoExistente
                ));

        return leitos.stream()
                .map(leito -> toLeitoResponseDTO(leito, ocupacaoPorIdLeito.get(leito.getId())))
                .toList();
    }

    private void validarLeitoDisponivelParaPaciente(OcupacaoLeito ocupacao, String cpfPaciente) {
        if (ocupacao.getPaciente().getCpf().equals(cpfPaciente)) {
            return;
        }

        throw negocio(ErrorCode.LEITO_JA_OCUPADO);
    }

    private void validarPacienteDisponivelParaLeito(OcupacaoLeito ocupacao, String codigoLeito) {
        if (ocupacao.getLeito().getCodigo().equals(codigoLeito)) {
            return;
        }

        throw negocio(ErrorCode.PACIENTE_JA_OCUPA_LEITO);
    }

    private Leito buscarLeitoPorCodigo(String codigoLeito) {
        return leitoRepository.findByCodigo(codigoLeito)
                .orElseThrow(() -> recursoNaoEncontrado(ErrorCode.LEITO_NAO_ENCONTRADO));
    }

    private Paciente buscarPacientePorCpf(String cpfPaciente) {
        return pacienteRepository.findByCpf(cpfPaciente)
                .orElseThrow(() -> recursoNaoEncontrado(ErrorCode.PACIENTE_NAO_ENCONTRADO));
    }

    private LeitoResponseDTO toLeitoResponseDTO(Leito leito, OcupacaoLeito ocupacao) {
        if (ocupacao == null) {
            return new LeitoResponseDTO(
                    leito.getCodigo(),
                    leito.getDescricao(),
                    Status.DESOCUPADO,
                    null
            );
        }

        return new LeitoResponseDTO(
                leito.getCodigo(),
                leito.getDescricao(),
                Status.OCUPADO,
                toPacienteResumoResponseDTO(ocupacao.getPaciente())
        );
    }

    private PacienteResumoResponseDTO toPacienteResumoResponseDTO(Paciente paciente) {
        return new PacienteResumoResponseDTO(
                paciente.getCpf(),
                paciente.getNome()
        );
    }

    private RuntimeException recursoNaoEncontrado(ErrorCode errorCode, Object... args) {
        return exceptionHelper.recursoNaoEncontrado(errorCode, args);
    }

    private RuntimeException negocio(ErrorCode errorCode, Object... args) {
        return exceptionHelper.negocio(errorCode, args);
    }
}