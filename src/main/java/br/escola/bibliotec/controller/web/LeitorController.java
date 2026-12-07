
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
    public String salvar(@Valid @ModelAttribute("leitor") Leitor leitor,
                         BindingResult resultado,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (leitorService.matriculaJaExiste(leitor)) {
            resultado.rejectValue("matricula", "duplicada",
                    "Já existe um leitor com esta matrícula");
        }

        if (resultado.hasErrors()) {
            model.addAttribute("tipos", TipoLeitor.values());
            return "leitores/form";
        }

        leitorService.salvar(leitor);

        redirectAttributes.addFlashAttribute(
                "mensagem", "Leitor salvo com sucesso!");

        return "redirect:/leitores";
    }
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Leitor leitor = leitorService.buscarPorId(id).orElseThrow();
        model.addAttribute("leitor", leitor);
        model.addAttribute("tipos", TipoLeitor.values());
        return "leitores/form";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        leitorService.excluir(id);
        return "redirect:/leitores";
    }
}
