package br.com.hospital.gestaoleitosapi.repositories;

import br.com.hospital.gestaoleitosapi.domain.entity.Leito;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeitoRepository extends JpaRepository<Leito, Long> {

    Optional<Leito> findByCodigo(String codigo);
}
