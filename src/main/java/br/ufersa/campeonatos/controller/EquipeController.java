package br.ufersa.campeonatos.controller;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Atleta;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.service.EquipeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/equipes")
public class EquipeController {

    private final EquipeService service;

    public EquipeController(EquipeService service) {
        this.service = service;
    }

    // Consultar (listagem)
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("equipes", service.listar());
        return "equipes/lista";
    }

    // Cadastrar: exibe formulário vazio
    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("equipe", new Equipe());
        return "equipes/form";
    }

    // Cadastrar: recebe o formulário
    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("equipe") Equipe equipe,
                            BindingResult erros, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            return "equipes/form";
        }
        service.cadastrar(equipe);
        redirect.addFlashAttribute("sucesso", "Equipe cadastrada.");
        return "redirect:/equipes";
    }

    // Detalhes: dados da equipe, seus atletas e formulário para adicionar atleta
    @GetMapping("/{id}")
    public String detalhes(@PathVariable Long id, Model model) {
        model.addAttribute("equipe", service.buscarComAtletas(id));
        model.addAttribute("atleta", new Atleta());
        return "equipes/detalhes";
    }

    // Editar: exibe formulário preenchido
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("equipe", service.buscarPorId(id));
        return "equipes/form";
    }

    // Editar: recebe o formulário
    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("equipe") Equipe equipe,
                            BindingResult erros, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            equipe.setId(id);
            return "equipes/form";
        }
        service.editar(id, equipe);
        redirect.addFlashAttribute("sucesso", "Equipe atualizada.");
        return "redirect:/equipes";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        service.excluir(id);
        redirect.addFlashAttribute("sucesso", "Equipe excluída, junto com seus atletas.");
        return "redirect:/equipes";
    }

    /** Qualquer violação de regra volta para a lista com a mensagem de erro. */
    @ExceptionHandler(RegraNegocioException.class)
    public String tratarRegra(RegraNegocioException e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erro", e.getMessage());
        return "redirect:/equipes";
    }
}
