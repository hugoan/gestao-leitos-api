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
import br.com.hospital.gestaoleitosapi.exceptions.NegocioException;
import br.com.hospital.gestaoleitosapi.exceptions.RecursoNaoEncontradoException;
import br.com.hospital.gestaoleitosapi.helpers.ExceptionHelper;
import br.com.hospital.gestaoleitosapi.repositories.LeitoRepository;
import br.com.hospital.gestaoleitosapi.repositories.OcupacaoLeitoRepository;
import br.com.hospital.gestaoleitosapi.repositories.PacienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OcupacaoLeitoServiceTest {

    private static final String CODIGO_LEITO = "<CODIGO_LEITO>";
    private static final String CODIGO_LEITO_DESTINO = "<CODIGO_LEITO_DESTINO>";
    private static final String CODIGO_LEITO_OCUPADO = "<CODIGO_LEITO_OCUPADO>";

    private static final String DESCRICAO_LEITO = "<DESCRICAO_LEITO>";
    private static final String DESCRICAO_LEITO_DESTINO = "<DESCRICAO_LEITO_DESTINO>";
    private static final String DESCRICAO_LEITO_OCUPADO = "<DESCRICAO_LEITO_OCUPADO>";

    private static final String CPF_PACIENTE = "<CPF_PACIENTE>";
    private static final String CPF_OUTRO_PACIENTE = "<CPF_OUTRO_PACIENTE>";

    private static final String NOME_PACIENTE = "<NOME_PACIENTE>";
    private static final String NOME_OUTRO_PACIENTE = "<NOME_OUTRO_PACIENTE>";

    @Mock
    private LeitoRepository leitoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private OcupacaoLeitoRepository ocupacaoLeitoRepository;

    private OcupacaoLeitoService service;

    @BeforeEach
    void setUp() {
        service = new OcupacaoLeitoService(
                leitoRepository,
                pacienteRepository,
                ocupacaoLeitoRepository,
                new ExceptionHelper()
        );
    }

    @Test
    @DisplayName("Deve ocupar leito com sucesso")
    void deveOcuparLeitoComSucesso() {
        Leito leito = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);

        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.of(leito));
        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO)).thenReturn(Optional.empty());
        when(ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(CPF_PACIENTE)).thenReturn(Optional.empty());

        LocalDateTime antes = LocalDateTime.now();

        service.ocuparLeito(CODIGO_LEITO, CPF_PACIENTE);

        LocalDateTime depois = LocalDateTime.now();

        ArgumentCaptor<OcupacaoLeito> captor = ArgumentCaptor.forClass(OcupacaoLeito.class);
        verify(ocupacaoLeitoRepository).save(captor.capture());

        OcupacaoLeito ocupacaoSalva = captor.getValue();

        assertThat(ocupacaoSalva.getLeito()).isEqualTo(leito);
        assertThat(ocupacaoSalva.getPaciente()).isEqualTo(paciente);
        assertThat(ocupacaoSalva.getDataEntrada()).isBetween(antes, depois);
        assertThat(ocupacaoSalva.getDataSaida()).isNull();
    }

    @Test
    @DisplayName("Deve lançar exceção ao ocupar leito inexistente")
    void deveLancarExcecaoAoOcuparLeitoInexistente() {
        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.ocuparLeito(CODIGO_LEITO, CPF_PACIENTE),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LEITO_NAO_ENCONTRADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.LEITO_NAO_ENCONTRADO.name());

        verify(leitoRepository).findByCodigo(CODIGO_LEITO);
        verifyNoInteractions(pacienteRepository);
        verifyNoInteractions(ocupacaoLeitoRepository);
    }

    @Test
    @DisplayName("Deve lançar exceção ao ocupar leito para paciente inexistente")
    void deveLancarExcecaoAoOcuparLeitoParaPacienteInexistente() {
        Leito leito = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);

        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.of(leito));
        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.ocuparLeito(CODIGO_LEITO, CPF_PACIENTE),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.PACIENTE_NAO_ENCONTRADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.PACIENTE_NAO_ENCONTRADO.name());

        verify(leitoRepository).findByCodigo(CODIGO_LEITO);
        verify(pacienteRepository).findByCpf(CPF_PACIENTE);
        verifyNoInteractions(ocupacaoLeitoRepository);
    }

    @Test
    @DisplayName("Deve lançar exceção ao ocupar leito já ocupado por outro paciente")
    void deveLancarExcecaoAoOcuparLeitoJaOcupadoPorOutroPaciente() {
        Leito leito = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        Paciente outroPaciente = criarPaciente(2L, CPF_OUTRO_PACIENTE, NOME_OUTRO_PACIENTE);
        OcupacaoLeito ocupacaoAtiva = criarOcupacao(leito, outroPaciente, LocalDateTime.now().minusDays(1), null);

        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.of(leito));
        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO))
                .thenReturn(Optional.of(ocupacaoAtiva));

        NegocioException exception = catchThrowableOfType(
                () -> service.ocuparLeito(CODIGO_LEITO, CPF_PACIENTE),
                NegocioException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LEITO_JA_OCUPADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.LEITO_JA_OCUPADO.name());

        verify(ocupacaoLeitoRepository, never()).save(any(OcupacaoLeito.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao ocupar leito quando paciente já ocupa outro leito")
    void deveLancarExcecaoAoOcuparLeitoQuandoPacienteJaOcupaOutroLeito() {
        Leito leitoDestino = criarLeito(1L, CODIGO_LEITO_DESTINO, DESCRICAO_LEITO_DESTINO);
        Leito leitoAtual = criarLeito(2L, CODIGO_LEITO, DESCRICAO_LEITO);
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        OcupacaoLeito ocupacaoAtiva = criarOcupacao(leitoAtual, paciente, LocalDateTime.now().minusDays(1), null);

        when(leitoRepository.findByCodigo(CODIGO_LEITO_DESTINO)).thenReturn(Optional.of(leitoDestino));
        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO_DESTINO))
                .thenReturn(Optional.empty());
        when(ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(CPF_PACIENTE))
                .thenReturn(Optional.of(ocupacaoAtiva));

        NegocioException exception = catchThrowableOfType(
                () -> service.ocuparLeito(CODIGO_LEITO_DESTINO, CPF_PACIENTE),
                NegocioException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.PACIENTE_JA_OCUPA_LEITO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.PACIENTE_JA_OCUPA_LEITO.name());

        verify(ocupacaoLeitoRepository, never()).save(any(OcupacaoLeito.class));
    }

    @Test
    @DisplayName("Deve desocupar leito com sucesso")
    void deveDesocuparLeitoComSucesso() {
        Leito leito = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        OcupacaoLeito ocupacao = criarOcupacao(leito, paciente, LocalDateTime.now().minusDays(1), null);

        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.of(leito));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO))
                .thenReturn(Optional.of(ocupacao));

        LocalDateTime antes = LocalDateTime.now();

        service.desocuparLeito(CODIGO_LEITO);

        LocalDateTime depois = LocalDateTime.now();

        assertThat(ocupacao.getDataSaida()).isBetween(antes, depois);
        verify(ocupacaoLeitoRepository).save(ocupacao);
    }

    @Test
    @DisplayName("Não deve salvar ao desocupar leito sem ocupação ativa")
    void naoDeveSalvarAoDesocuparLeitoSemOcupacaoAtiva() {
        Leito leito = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);

        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.of(leito));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO))
                .thenReturn(Optional.empty());

        service.desocuparLeito(CODIGO_LEITO);

        verify(ocupacaoLeitoRepository, never()).save(any(OcupacaoLeito.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao desocupar leito inexistente")
    void deveLancarExcecaoAoDesocuparLeitoInexistente() {
        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.desocuparLeito(CODIGO_LEITO),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LEITO_NAO_ENCONTRADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.LEITO_NAO_ENCONTRADO.name());

        verifyNoInteractions(ocupacaoLeitoRepository);
    }

    @Test
    @DisplayName("Deve transferir paciente com sucesso")
    void deveTransferirPacienteComSucesso() {
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        Leito leitoAtual = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);
        Leito leitoDestino = criarLeito(2L, CODIGO_LEITO_DESTINO, DESCRICAO_LEITO_DESTINO);
        OcupacaoLeito ocupacaoAtual = criarOcupacao(leitoAtual, paciente, LocalDateTime.now().minusDays(1), null);

        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(leitoRepository.findByCodigo(CODIGO_LEITO_DESTINO)).thenReturn(Optional.of(leitoDestino));
        when(ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(CPF_PACIENTE))
                .thenReturn(Optional.of(ocupacaoAtual));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO_DESTINO))
                .thenReturn(Optional.empty());

        LocalDateTime antes = LocalDateTime.now();

        service.transferirPaciente(CPF_PACIENTE, CODIGO_LEITO_DESTINO);

        LocalDateTime depois = LocalDateTime.now();

        ArgumentCaptor<OcupacaoLeito> captor = ArgumentCaptor.forClass(OcupacaoLeito.class);
        verify(ocupacaoLeitoRepository, times(2)).save(captor.capture());

        List<OcupacaoLeito> ocupacoesSalvas = captor.getAllValues();

        OcupacaoLeito ocupacaoFinalizada = ocupacoesSalvas.get(0);
        OcupacaoLeito novaOcupacao = ocupacoesSalvas.get(1);

        assertThat(ocupacaoFinalizada).isEqualTo(ocupacaoAtual);
        assertThat(ocupacaoFinalizada.getDataSaida()).isBetween(antes, depois);

        assertThat(novaOcupacao.getLeito()).isEqualTo(leitoDestino);
        assertThat(novaOcupacao.getPaciente()).isEqualTo(paciente);
        assertThat(novaOcupacao.getDataEntrada()).isBetween(antes, depois);
        assertThat(novaOcupacao.getDataSaida()).isNull();
    }

    @Test
    @DisplayName("Não deve transferir paciente quando leito destino é o mesmo leito atual")
    void naoDeveTransferirPacienteQuandoLeitoDestinoForOMesmoLeitoAtual() {
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        Leito leitoAtual = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);
        OcupacaoLeito ocupacaoAtual = criarOcupacao(leitoAtual, paciente, LocalDateTime.now().minusDays(1), null);

        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.of(leitoAtual));
        when(ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(CPF_PACIENTE))
                .thenReturn(Optional.of(ocupacaoAtual));

        service.transferirPaciente(CPF_PACIENTE, CODIGO_LEITO);

        verify(ocupacaoLeitoRepository, never()).findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO);
        verify(ocupacaoLeitoRepository, never()).save(any(OcupacaoLeito.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao transferir paciente inexistente")
    void deveLancarExcecaoAoTransferirPacienteInexistente() {
        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.transferirPaciente(CPF_PACIENTE, CODIGO_LEITO_DESTINO),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.PACIENTE_NAO_ENCONTRADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.PACIENTE_NAO_ENCONTRADO.name());

        verifyNoInteractions(leitoRepository);
        verifyNoInteractions(ocupacaoLeitoRepository);
    }

    @Test
    @DisplayName("Deve lançar exceção ao transferir paciente para leito inexistente")
    void deveLancarExcecaoAoTransferirPacienteParaLeitoInexistente() {
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);

        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(leitoRepository.findByCodigo(CODIGO_LEITO_DESTINO)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.transferirPaciente(CPF_PACIENTE, CODIGO_LEITO_DESTINO),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LEITO_NAO_ENCONTRADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.LEITO_NAO_ENCONTRADO.name());

        verifyNoInteractions(ocupacaoLeitoRepository);
    }

    @Test
    @DisplayName("Deve lançar exceção ao transferir paciente sem leito ativo")
    void deveLancarExcecaoAoTransferirPacienteSemLeitoAtivo() {
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        Leito leitoDestino = criarLeito(2L, CODIGO_LEITO_DESTINO, DESCRICAO_LEITO_DESTINO);

        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(leitoRepository.findByCodigo(CODIGO_LEITO_DESTINO)).thenReturn(Optional.of(leitoDestino));
        when(ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(CPF_PACIENTE))
                .thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.transferirPaciente(CPF_PACIENTE, CODIGO_LEITO_DESTINO),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.PACIENTE_SEM_LEITO_ATIVO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.PACIENTE_SEM_LEITO_ATIVO.name());

        verify(ocupacaoLeitoRepository, never()).save(any(OcupacaoLeito.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao transferir paciente para leito destino ocupado")
    void deveLancarExcecaoAoTransferirPacienteParaLeitoDestinoOcupado() {
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        Paciente outroPaciente = criarPaciente(2L, CPF_OUTRO_PACIENTE, NOME_OUTRO_PACIENTE);

        Leito leitoAtual = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);
        Leito leitoDestino = criarLeito(2L, CODIGO_LEITO_DESTINO, DESCRICAO_LEITO_DESTINO);

        OcupacaoLeito ocupacaoAtual = criarOcupacao(leitoAtual, paciente, LocalDateTime.now().minusDays(1), null);
        OcupacaoLeito ocupacaoDestino = criarOcupacao(leitoDestino, outroPaciente, LocalDateTime.now().minusDays(1), null);

        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(leitoRepository.findByCodigo(CODIGO_LEITO_DESTINO)).thenReturn(Optional.of(leitoDestino));
        when(ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(CPF_PACIENTE))
                .thenReturn(Optional.of(ocupacaoAtual));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO_DESTINO))
                .thenReturn(Optional.of(ocupacaoDestino));

        NegocioException exception = catchThrowableOfType(
                () -> service.transferirPaciente(CPF_PACIENTE, CODIGO_LEITO_DESTINO),
                NegocioException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LEITO_DESTINO_OCUPADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.LEITO_DESTINO_OCUPADO.name());

        verify(ocupacaoLeitoRepository, never()).save(any(OcupacaoLeito.class));
    }

    @Test
    @DisplayName("Deve buscar leito do paciente com sucesso")
    void deveBuscarLeitoDoPacienteComSucesso() {
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        Leito leito = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);
        OcupacaoLeito ocupacao = criarOcupacao(leito, paciente, LocalDateTime.now().minusDays(1), null);

        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(CPF_PACIENTE))
                .thenReturn(Optional.of(ocupacao));

        LeitoPacienteResponseDTO response = service.buscarLeitoDoPaciente(CPF_PACIENTE);

        LeitoPacienteResponseDTO esperado = new LeitoPacienteResponseDTO(
                CPF_PACIENTE,
                NOME_PACIENTE,
                CODIGO_LEITO,
                DESCRICAO_LEITO,
                Status.OCUPADO
        );

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(esperado);
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar leito de paciente inexistente")
    void deveLancarExcecaoAoBuscarLeitoDePacienteInexistente() {
        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.buscarLeitoDoPaciente(CPF_PACIENTE),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.PACIENTE_NAO_ENCONTRADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.PACIENTE_NAO_ENCONTRADO.name());

        verifyNoInteractions(ocupacaoLeitoRepository);
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar leito de paciente sem leito ativo")
    void deveLancarExcecaoAoBuscarLeitoDePacienteSemLeitoAtivo() {
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);

        when(pacienteRepository.findByCpf(CPF_PACIENTE)).thenReturn(Optional.of(paciente));
        when(ocupacaoLeitoRepository.findByPacienteCpfAndDataSaidaIsNull(CPF_PACIENTE))
                .thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.buscarLeitoDoPaciente(CPF_PACIENTE),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.PACIENTE_SEM_LEITO_ATIVO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.PACIENTE_SEM_LEITO_ATIVO.name());
    }

    @Test
    @DisplayName("Deve consultar status de leito ocupado")
    void deveConsultarStatusDeLeitoOcupado() {
        Leito leito = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        OcupacaoLeito ocupacao = criarOcupacao(leito, paciente, LocalDateTime.now().minusDays(1), null);

        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.of(leito));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO))
                .thenReturn(Optional.of(ocupacao));

        StatusLeitoResponseDTO response = service.consultarStatusLeito(CODIGO_LEITO);

        StatusLeitoResponseDTO esperado = new StatusLeitoResponseDTO(
                CODIGO_LEITO,
                DESCRICAO_LEITO,
                Status.OCUPADO,
                new PacienteResumoResponseDTO(CPF_PACIENTE, NOME_PACIENTE)
        );

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(esperado);
    }

    @Test
    @DisplayName("Deve consultar status de leito desocupado")
    void deveConsultarStatusDeLeitoDesocupado() {
        Leito leito = criarLeito(1L, CODIGO_LEITO, DESCRICAO_LEITO);

        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.of(leito));
        when(ocupacaoLeitoRepository.findByLeitoCodigoAndDataSaidaIsNull(CODIGO_LEITO))
                .thenReturn(Optional.empty());

        StatusLeitoResponseDTO response = service.consultarStatusLeito(CODIGO_LEITO);

        StatusLeitoResponseDTO esperado = new StatusLeitoResponseDTO(
                CODIGO_LEITO,
                DESCRICAO_LEITO,
                Status.DESOCUPADO,
                null
        );

        assertThat(response)
                .usingRecursiveComparison()
                .isEqualTo(esperado);
    }

    @Test
    @DisplayName("Deve lançar exceção ao consultar status de leito inexistente")
    void deveLancarExcecaoAoConsultarStatusDeLeitoInexistente() {
        when(leitoRepository.findByCodigo(CODIGO_LEITO)).thenReturn(Optional.empty());

        RecursoNaoEncontradoException exception = catchThrowableOfType(
                () -> service.consultarStatusLeito(CODIGO_LEITO),
                RecursoNaoEncontradoException.class
        );

        assertThat(exception).isNotNull();
        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.LEITO_NAO_ENCONTRADO);
        assertThat(exception.getCode()).isEqualTo(ErrorCode.LEITO_NAO_ENCONTRADO.name());

        verifyNoInteractions(ocupacaoLeitoRepository);
    }

    @Test
    @DisplayName("Deve listar leitos com seus respectivos status")
    void deveListarLeitosComSeusRespectivosStatus() {
        Leito leitoOcupado = criarLeito(1L, CODIGO_LEITO_OCUPADO, DESCRICAO_LEITO_OCUPADO);
        Leito leitoDesocupado = criarLeito(2L, CODIGO_LEITO, DESCRICAO_LEITO);
        Paciente paciente = criarPaciente(1L, CPF_PACIENTE, NOME_PACIENTE);
        OcupacaoLeito ocupacao = criarOcupacao(leitoOcupado, paciente, LocalDateTime.now().minusDays(1), null);

        when(leitoRepository.findAll()).thenReturn(List.of(leitoOcupado, leitoDesocupado));
        when(ocupacaoLeitoRepository.findByDataSaidaIsNull()).thenReturn(List.of(ocupacao));

        List<LeitoResponseDTO> response = service.listarLeitos();

        List<LeitoResponseDTO> esperado = List.of(
                new LeitoResponseDTO(
                        CODIGO_LEITO_OCUPADO,
                        DESCRICAO_LEITO_OCUPADO,
                        Status.OCUPADO,
                        new PacienteResumoResponseDTO(CPF_PACIENTE, NOME_PACIENTE)
                ),
                new LeitoResponseDTO(
                        CODIGO_LEITO,
                        DESCRICAO_LEITO,
                        Status.DESOCUPADO,
                        null
                )
        );

        assertThat(response)
                .usingRecursiveFieldByFieldElementComparator()
                .containsExactlyElementsOf(esperado);
    }

    private Leito criarLeito(Long id, String codigo, String descricao) {
        Leito leito = new Leito();
        leito.setId(id);
        leito.setCodigo(codigo);
        leito.setDescricao(descricao);
        return leito;
    }

    private Paciente criarPaciente(Long id, String cpf, String nome) {
        Paciente paciente = new Paciente();
        paciente.setId(id);
        paciente.setCpf(cpf);
        paciente.setNome(nome);
        return paciente;
    }

    private OcupacaoLeito criarOcupacao(
            Leito leito,
            Paciente paciente,
            LocalDateTime dataEntrada,
            LocalDateTime dataSaida
    ) {
        OcupacaoLeito ocupacao = new OcupacaoLeito();
        ocupacao.setLeito(leito);
        ocupacao.setPaciente(paciente);
        ocupacao.setDataEntrada(dataEntrada);
        ocupacao.setDataSaida(dataSaida);
        return ocupacao;
    }
}