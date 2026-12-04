package br.ufersa.campeonatos.controller;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Atleta;
import br.ufersa.campeonatos.service.AtletaService;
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

/**
 * Atleta é parte da equipe (composição), por isso as rotas ficam
 * dentro de /equipes/{equipeId}. A listagem e o formulário de inclusão
 * ficam na tela de detalhes da equipe (equipes/detalhes).
 *
 * Em "redirect:/equipes/{equipeId}" o Spring preenche {equipeId}
 * com o valor da URL da requisição atual.
 */
@Controller
@RequestMapping("/equipes/{equipeId}/atletas")
public class AtletaController {

    private final AtletaService atletaService;
    private final EquipeService equipeService;

    public AtletaController(AtletaService atletaService, EquipeService equipeService) {
        this.atletaService = atletaService;
        this.equipeService = equipeService;
    }

    // Cadastrar: recebe o formulário da tela de detalhes da equipe
    @PostMapping
    public String adicionar(@PathVariable Long equipeId,
                            @Valid @ModelAttribute("atleta") Atleta atleta,
                            BindingResult erros, Model model, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            model.addAttribute("equipe", equipeService.buscarComAtletas(equipeId));
            return "equipes/detalhes";
        }
        atletaService.adicionar(equipeId, atleta);
        redirect.addFlashAttribute("sucesso", "Atleta adicionado.");
        return "redirect:/equipes/{equipeId}";
    }

    // Editar: exibe formulário preenchido
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long equipeId, @PathVariable Long id, Model model) {
        model.addAttribute("equipe", equipeService.buscarPorId(equipeId));
        model.addAttribute("atleta", atletaService.buscarPorId(equipeId, id));
        return "atletas/form";
    }

    // Editar: recebe o formulário
    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long equipeId, @PathVariable Long id,
                            @Valid @ModelAttribute("atleta") Atleta atleta,
                            BindingResult erros, Model model, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            atleta.setId(id);
            model.addAttribute("equipe", equipeService.buscarPorId(equipeId));
            return "atletas/form";
        }
        atletaService.editar(equipeId, id, atleta);
        redirect.addFlashAttribute("sucesso", "Atleta atualizado.");
        return "redirect:/equipes/{equipeId}";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long equipeId, @PathVariable Long id, RedirectAttributes redirect) {
        atletaService.excluir(equipeId, id);
        redirect.addFlashAttribute("sucesso", "Atleta excluído.");
        return "redirect:/equipes/{equipeId}";
    }

    /** Qualquer violação de regra volta para os detalhes da equipe com a mensagem de erro. */
    @ExceptionHandler(RegraNegocioException.class)
    public String tratarRegra(RegraNegocioException e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erro", e.getMessage());
        return "redirect:/equipes/{equipeId}";
    }
}
