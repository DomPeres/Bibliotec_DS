
package br.escola.bibliotec.repository;

import br.escola.bibliotec.model.Leitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LeitorRepository extends JpaRepository<Leitor, Long> {

    Optional<Leitor> findByMatricula(String matricula);

    boolean existsByMatricula(String matricula);
}
