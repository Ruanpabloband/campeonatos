package br.ufersa.campeonatos.model;

/**
 * Estados da partida.
 * AGENDADA -> FINALIZADA (ao registrar o resultado)
 */
public enum SituacaoPartida {

    AGENDADA("Agendada"),
    FINALIZADA("Finalizada");

    private final String descricao;

    SituacaoPartida(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
