package br.ufersa.campeonatos.controller;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.service.CampeonatoService;
import br.ufersa.campeonatos.service.ClassificacaoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ClassificacaoController {

    private final ClassificacaoService classificacaoService;
    private final CampeonatoService campeonatoService;

    public ClassificacaoController(ClassificacaoService classificacaoService, CampeonatoService campeonatoService) {
        this.classificacaoService = classificacaoService;
        this.campeonatoService = campeonatoService;
    }

    // RF07: tabela de classificação
    @GetMapping("/campeonatos/{id}/classificacao")
    public String exibir(@PathVariable Long id, Model model) {
        model.addAttribute("campeonato", campeonatoService.buscarPorId(id));
        model.addAttribute("linhas", classificacaoService.calcular(id));
        return "classificacao/tabela";
    }

    /** Campeonato inexistente: volta para a lista com a mensagem de erro. */
    @ExceptionHandler(RegraNegocioException.class)
    public String tratarRegra(RegraNegocioException e, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erro", e.getMessage());
        return "redirect:/campeonatos";
    }
}
