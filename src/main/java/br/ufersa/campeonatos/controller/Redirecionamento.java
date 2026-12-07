package br.ufersa.campeonatos.controller;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;

/**
 * Monta o redirecionamento de volta para a página de origem (cabeçalho Referer).
 * Só o caminho é usado, nunca outro site. Se o Referer faltar ou for inválido,
 * volta para a lista de campeonatos.
 */
final class Redirecionamento {

    private static final String PADRAO = "redirect:/campeonatos";

    private Redirecionamento() {
    }

    static String paraOrigem(HttpServletRequest request) {
        String origem = request.getHeader("Referer");
        if (!"POST".equals(request.getMethod()) || origem == null) {
            return PADRAO;
        }
        try {
            String caminho = URI.create(origem).getPath();
            return (caminho == null || caminho.isBlank()) ? PADRAO : "redirect:" + caminho;
        } catch (IllegalArgumentException e) {
            return PADRAO; // Referer mal formado
        }
    }
}
