
package br.escola.bibliotec.service;

import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.repository.LeitorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;

    public LeitorService(LeitorRepository leitorRepository) {
        this.leitorRepository = leitorRepository;
    }

    public List<Leitor> listarTodos() {
        return leitorRepository.findAllByOrderByNomeAsc();
    }

    public Optional<Leitor> buscarPorId(Long id) {
        return leitorRepository.findById(id);
    }

    public void salvar(Leitor leitor) {
        if (leitor.getNome() != null) {
            leitor.setNome(leitor.getNome().trim());
        }

        if (leitor.getMatricula() != null) {
            leitor.setMatricula(leitor.getMatricula().trim());
        }

        if (leitor.getEmail() != null) {
            leitor.setEmail(leitor.getEmail().trim());
        }

        leitorRepository.save(leitor);
    }

    public void excluir(Long id) {
        leitorRepository.deleteById(id);
    }

    public boolean matriculaJaExiste(Leitor leitor) {
        String matricula = leitor.getMatricula();

        if (matricula == null || matricula.isBlank()) {
            return false;
        }

        return leitorRepository.findByMatricula(matricula.trim())
                .filter(existente -> !existente.getId().equals(leitor.getId()))
                .isPresent();
    }
}
