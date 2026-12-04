package br.ufersa.campeonatos.controller;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.service.CampeonatoService;
import br.ufersa.campeonatos.service.PartidaService;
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
public class PartidaController {

    private final PartidaService partidaService;
    private final CampeonatoService campeonatoService;

    public PartidaController(PartidaService partidaService, CampeonatoService campeonatoService) {
        this.partidaService = partidaService;
        this.campeonatoService = campeonatoService;
    }

    // Tela de partidas do campeonato, agrupadas por rodada
    @GetMapping("/campeonatos/{id}/partidas")
    public String listar(@PathVariable Long id, Model model) {
        model.addAttribute("campeonato", campeonatoService.buscarPorId(id));
        model.addAttribute("rodadas", partidaService.listarPorRodada(id));
        return "partidas/lista";
    }

    // RF06: registrar resultado. Campos vazios chegam como null e o service recusa.
    @PostMapping("/partidas/{id}/resultado")
    public String registrarResultado(@PathVariable Long id,
                                     @RequestParam(required = false) Integer golsMandante,
                                     @RequestParam(required = false) Integer golsVisitante,
                                     RedirectAttributes redirect) {
        Partida partida = partidaService.registrarResultado(id, golsMandante, golsVisitante);
        redirect.addFlashAttribute("sucesso", "Resultado registrado.");
        return "redirect:/campeonatos/" + partida.getCampeonato().getId() + "/partidas";
    }

    /** Mesmo tratamento do InscricaoController: nas ações (POST) volta para a página de origem. */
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
