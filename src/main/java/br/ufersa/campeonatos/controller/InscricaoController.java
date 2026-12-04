package br.ufersa.campeonatos.controller;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Inscricao;
import br.ufersa.campeonatos.service.CampeonatoService;
import br.ufersa.campeonatos.service.EquipeService;
import br.ufersa.campeonatos.service.InscricaoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;

@Controller
public class InscricaoController {

    private final InscricaoService inscricaoService;
    private final CampeonatoService campeonatoService;
    private final EquipeService equipeService;

    public InscricaoController(InscricaoService inscricaoService,
                               CampeonatoService campeonatoService,
                               EquipeService equipeService) {
        this.inscricaoService = inscricaoService;
        this.campeonatoService = campeonatoService;
        this.equipeService = equipeService;
    }

    // Tela de inscrições do campeonato
    @GetMapping("/campeonatos/{id}/inscricoes")
    public String listar(@PathVariable Long id, Model model) {
        model.addAttribute("campeonato", campeonatoService.buscarPorId(id));
        model.addAttribute("inscricoes", inscricaoService.listarPorCampeonato(id));
        model.addAttribute("aprovadas", inscricaoService.contarAprovadas(id));
        model.addAttribute("equipes", equipeService.listar());
        return "inscricoes/lista";
    }

    // RF03: inscrever equipe
    @PostMapping("/campeonatos/{id}/inscricoes")
    public String inscrever(@PathVariable Long id, @RequestParam Long equipeId, RedirectAttributes redirect) {
        inscricaoService.inscrever(id, equipeId);
        redirect.addFlashAttribute("sucesso", "Equipe inscrita. A inscrição aguarda aprovação.");
        return "redirect:/campeonatos/{id}/inscricoes";
    }

    // RF04: aprovar
    @PostMapping("/inscricoes/{id}/aprovar")
    public String aprovar(@PathVariable Long id, RedirectAttributes redirect) {
        Inscricao inscricao = inscricaoService.aprovar(id);
        redirect.addFlashAttribute("sucesso", "Inscrição aprovada.");
        return voltarParaInscricoes(inscricao);
    }

    // RF04: recusar
    @PostMapping("/inscricoes/{id}/recusar")
    public String recusar(@PathVariable Long id, RedirectAttributes redirect) {
        Inscricao inscricao = inscricaoService.recusar(id);
        redirect.addFlashAttribute("sucesso", "Inscrição recusada.");
        return voltarParaInscricoes(inscricao);
    }

    private String voltarParaInscricoes(Inscricao inscricao) {
        return "redirect:/campeonatos/" + inscricao.getCampeonato().getId() + "/inscricoes";
    }

    /**
     * Qualquer violação de regra mostra a mensagem de erro.
     * Nas ações (POST) o usuário volta para a página de onde veio (cabeçalho Referer),
     * que é a tela de inscrições do campeonato. Só o caminho é usado, nunca outro site.
     * Se a própria tela (GET) falhar, por exemplo campeonato inexistente, volta para a lista.
     */
    @ExceptionHandler(RegraNegocioException.class)
    public String tratarRegra(RegraNegocioException e, HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("erro", e.getMessage());
        String origem = request.getHeader("Referer");
        if ("POST".equals(request.getMethod()) && origem != null) {
            return "redirect:" + URI.create(origem).getPath();
        }
        return "redirect:/campeonatos";
    }
}
