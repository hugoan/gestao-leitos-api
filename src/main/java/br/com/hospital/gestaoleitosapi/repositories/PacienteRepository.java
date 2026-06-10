package br.com.hospital.gestaoleitosapi.repositories;

import br.com.hospital.gestaoleitosapi.domain.entity.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PacienteRepository extends JpaRepository<Paciente, Long> {

    Optional<Paciente> findByCpf(String cpf);
}
