package br.com.hospital.gestaoleitosapi.repositories;

import br.com.hospital.gestaoleitosapi.domain.entity.OcupacaoLeito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OcupacaoLeitoRepository extends JpaRepository<OcupacaoLeito, Long> {

    Optional<OcupacaoLeito> findByLeitoCodigoAndDataSaidaIsNull(String codigoLeito);

    Optional<OcupacaoLeito> findByPacienteCpfAndDataSaidaIsNull(String cpfPaciente);

    List<OcupacaoLeito> findByDataSaidaIsNull();
}
