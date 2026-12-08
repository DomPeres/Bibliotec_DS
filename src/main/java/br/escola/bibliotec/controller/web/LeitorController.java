package br.escola.bibliotec.controller.web;

import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.TipoLeitor;
import br.escola.bibliotec.service.LeitorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/leitores")
public class LeitorController {

    private final LeitorService leitorService;

    public LeitorController(LeitorService leitorService) {
        this.leitorService = leitorService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("leitores", leitorService.listarTodos());
        return "leitores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("leitor", new Leitor());
        model.addAttribute("tipos", TipoLeitor.values());
        return "leitores/form";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("leitor") Leitor leitor,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (leitorService.matriculaJaExiste(leitor)) {
            resultado.rejectValue(
                    "matricula",
                    "matricula.duplicada",
                    "Já existe um leitor com esta matrícula."
            );
        }

        if (resultado.hasErrors()) {
            model.addAttribute("tipos", TipoLeitor.values());
            return "leitores/form";
        }

        String mensagem = leitor.getId() == null
                ? "Leitor cadastrado com sucesso!"
                : "Leitor atualizado com sucesso!";

        leitorService.salvar(leitor);

        redirectAttributes.addFlashAttribute("mensagem", mensagem);

        return "redirect:/leitores";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        var leitor = leitorService.buscarPorId(id);

        if (leitor.isEmpty()) {
            return "redirect:/leitores";
        }

        model.addAttribute("leitor", leitor.get());
        model.addAttribute("tipos", TipoLeitor.values());

        return "leitores/form";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        leitorService.excluir(id);

        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Leitor excluído com sucesso!"
        );

        return "redirect:/leitores";
    }
}