
package br.escola.bibliotec.controller.web;

import br.escola.bibliotec.model.Emprestimo;
import br.escola.bibliotec.repository.EmprestimoRepository;
import br.escola.bibliotec.repository.LeitorRepository;
import br.escola.bibliotec.service.EmprestimoService;
import br.escola.bibliotec.service.LivroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;
    private final LivroService livroService;
    private final LeitorRepository leitorRepository;
    private final EmprestimoRepository emprestimoRepository;

    public EmprestimoController(
            EmprestimoService emprestimoService,
            LivroService livroService,
            LeitorRepository leitorRepository,
            EmprestimoRepository emprestimoRepository) {

        this.emprestimoService = emprestimoService;
        this.livroService = livroService;
        this.leitorRepository = leitorRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("emprestimos",
                emprestimoRepository.findAll());

        return "emprestimos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("emprestimo", new Emprestimo());
        model.addAttribute("livros", livroService.listarTodos());
        model.addAttribute("leitores", leitorRepository.findAll());

        return "emprestimos/form";
    }

    @PostMapping
    public String salvar(
            @RequestParam Long livroId,
            @RequestParam Long leitorId,
            RedirectAttributes redirectAttributes) {

        try {
            emprestimoService.realizarEmprestimo(livroId, leitorId);

            redirectAttributes.addFlashAttribute(
                    "mensagem",
                    "Empréstimo realizado com sucesso!"
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );
        }

        return "redirect:/emprestimos";
    }

    @PostMapping("/{id}/devolver")
    public String devolver(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            emprestimoService.devolverEmprestimo(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem",
                    "Livro devolvido com sucesso!"
            );

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "erro",
                    e.getMessage()
            );
        }

        return "redirect:/emprestimos";
    }
}
