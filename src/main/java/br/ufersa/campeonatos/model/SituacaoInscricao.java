package br.ufersa.campeonatos.model;

/**
 * Estados da inscrição.
 * PENDENTE -> APROVADA
 * PENDENTE -> RECUSADA
 */
public enum SituacaoInscricao {

    PENDENTE("Pendente"),
    APROVADA("Aprovada"),
    RECUSADA("Recusada");

    private final String descricao;

    SituacaoInscricao(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
