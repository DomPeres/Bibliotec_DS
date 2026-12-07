
package br.escola.bibliotec.repository;

import br.escola.bibliotec.model.Emprestimo;
import br.escola.bibliotec.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    long countByLeitorIdAndStatus(Long leitorId, StatusEmprestimo status);

}
