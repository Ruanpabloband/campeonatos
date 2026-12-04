package br.ufersa.campeonatos.controller;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

/**
 * Vale para todos os controllers: remove espaços das pontas dos textos
 * enviados pelos formulários e transforma texto vazio em null.
 * Assim "Equipe A " não escapa da verificação de nome repetido e um
 * campo opcional deixado em branco (ex.: cidade) é gravado como null.
 */
@ControllerAdvice
public class FormularioControllerAdvice {

    @InitBinder
    public void configurar(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}
