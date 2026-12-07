
package br.escola.bibliotec.service;

import br.escola.bibliotec.model.*;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LeitorRepository;
import br.escola.bibliotec.repository.LivroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LeitorRepository leitorRepository;
    private final LivroRepository livroRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            LeitorRepository leitorRepository,
            LivroRepository livroRepository) {

        this.emprestimoRepository = emprestimoRepository;
        this.leitorRepository = leitorRepository;
        this.livroRepository = livroRepository;
    }

    @Transactional
    public Emprestimo realizarEmprestimo(Long livroId, Long leitorId) {

        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new RuntimeException("Livro não encontrado"));

        Leitor leitor = leitorRepository.findById(leitorId)
                .orElseThrow(() -> new RuntimeException("Leitor não encontrado"));

        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new RuntimeException("Não existem exemplares disponíveis");
        }

        long emprestimosAtivos = emprestimoRepository
                .countByLeitorIdAndStatus(leitorId, StatusEmprestimo.ATIVO);

        if (emprestimosAtivos >= 3) {
            throw new RuntimeException("O leitor já possui 3 empréstimos ativos");
        }

        Emprestimo emprestimo = new Emprestimo();

        emprestimo.setLivro(livro);
        emprestimo.setLeitor(leitor);
        emprestimo.setDataEmprestimo(java.time.LocalDate.now());
        emprestimo.setDataPrevistaDevolucao(
                java.time.LocalDate.now().plusDays(7));
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() - 1);

        livroRepository.save(livro);

        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo devolverEmprestimo(Long emprestimoId) {

        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() -> new RuntimeException("Empréstimo não encontrado"));

        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new RuntimeException("Este empréstimo já foi devolvido");
        }

        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setDataDevolucao(java.time.LocalDate.now());

        Livro livro = emprestimo.getLivro();

        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() + 1);

        livroRepository.save(livro);

        return emprestimoRepository.save(emprestimo);
    }

}
