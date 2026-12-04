package br.ufersa.campeonatos.model;

/**
 * Estados do campeonato (ver diagrama de estados).
 * EM_PLANEJAMENTO -> INSCRICOES_ABERTAS -> EM_ANDAMENTO -> ENCERRADO
 * Qualquer estado antes de ENCERRADO pode ir para CANCELADO.
 */
public enum SituacaoCampeonato {

    EM_PLANEJAMENTO("Em planejamento"),
    INSCRICOES_ABERTAS("Inscrições abertas"),
    EM_ANDAMENTO("Em andamento"),
    ENCERRADO("Encerrado"),
    CANCELADO("Cancelado");

    private final String descricao;

    SituacaoCampeonato(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
