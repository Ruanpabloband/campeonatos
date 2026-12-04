package br.ufersa.campeonatos.controller;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.service.CampeonatoService;
import jakarta.servlet.http.HttpServletRequest;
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

import java.util.List;

@Controller
@RequestMapping("/campeonatos")
public class CampeonatoController {

    private final CampeonatoService service;

    public CampeonatoController(CampeonatoService service) {
        this.service = service;
    }

    // Consultar (listagem)
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("campeonatos", service.listar());
        return "campeonatos/lista";
    }

    // Cadastrar: exibe formulário vazio
    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("campeonato", new Campeonato());
        return "campeonatos/form";
    }

    // Cadastrar: recebe o formulário
    @PostMapping
    public String cadastrar(@Valid @ModelAttribute("campeonato") Campeonato campeonato,
                            BindingResult erros, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            return "campeonatos/form";
        }
        service.cadastrar(campeonato);
        redirect.addFlashAttribute("sucesso", "Campeonato cadastrado.");
        return "redirect:/campeonatos";
    }

    // Editar: exibe formulário preenchido
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("campeonato", service.buscarPorId(id));
        return "campeonatos/form";
    }

    // Editar: recebe o formulário
    @PostMapping("/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("campeonato") Campeonato campeonato,
                            BindingResult erros, RedirectAttributes redirect) {
        if (erros.hasErrors()) {
            campeonato.setId(id);
            return "campeonatos/form";
        }
        service.editar(id, campeonato);
        redirect.addFlashAttribute("sucesso", "Campeonato atualizado.");
        return "redirect:/campeonatos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        service.excluir(id);
        redirect.addFlashAttribute("sucesso", "Campeonato excluído.");
        return "redirect:/campeonatos";
    }

    @PostMapping("/{id}/abrir-inscricoes")
    public String abrirInscricoes(@PathVariable Long id, RedirectAttributes redirect) {
        service.abrirInscricoes(id);
        redirect.addFlashAttribute("sucesso", "Inscrições abertas.");
        return "redirect:/campeonatos";
    }

    // RN04 + RF05: botão fica na tela de inscrições
    @PostMapping("/{id}/iniciar")
    public String iniciar(@PathVariable Long id, RedirectAttributes redirect) {
        List<Partida> partidas = service.iniciar(id);
        redirect.addFlashAttribute("sucesso",
                "Campeonato iniciado: " + partidas.size() + " partidas geradas.");
        return "redirect:/campeonatos/{id}/partidas";
    }

    // RF08 + RN06: botão fica na tela de partidas
    @PostMapping("/{id}/encerrar")
    public String encerrar(@PathVariable Long id, RedirectAttributes redirect) {
        service.encerrar(id);
        redirect.addFlashAttribute("sucesso", "Campeonato encerrado.");
        return "redirect:/campeonatos/{id}/classificacao";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        service.cancelar(id);
        redirect.addFlashAttribute("sucesso", "Campeonato cancelado.");
        return "redirect:/campeonatos";
    }

    /**
     * Qualquer violação de regra volta para a lista com a mensagem de erro.
     * Exceções: erro ao iniciar volta para a tela de inscrições e erro ao encerrar
     * volta para a tela de partidas, que é onde ficam esses botões.
     */
    @ExceptionHandler(RegraNegocioException.class)
    public String tratarRegra(RegraNegocioException e, HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erro", e.getMessage());
        String uri = request.getRequestURI();
        if (uri.endsWith("/iniciar")) {
            return "redirect:/campeonatos/{id}/inscricoes";
        }
        if (uri.endsWith("/encerrar")) {
            return "redirect:/campeonatos/{id}/partidas";
        }
        return "redirect:/campeonatos";
    }
}
