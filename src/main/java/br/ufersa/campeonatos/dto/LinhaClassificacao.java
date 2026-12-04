package br.ufersa.campeonatos.dto;

import br.ufersa.campeonatos.model.Equipe;

/**
 * Uma linha da tabela de classificação (RF07).
 * Não é entidade (não vai para o banco): é calculada a cada consulta
 * a partir das partidas finalizadas.
 */
public class LinhaClassificacao {

    public static final int PONTOS_VITORIA = 3;
    public static final int PONTOS_EMPATE = 1;

    private final Equipe equipe;
    private int jogos;
    private int vitorias;
    private int empates;
    private int derrotas;
    private int golsPro;
    private int golsContra;

    public LinhaClassificacao(Equipe equipe) {
        this.equipe = equipe;
    }

    /** Soma o resultado de uma partida do ponto de vista desta equipe. */
    public void registrarPartida(int golsFeitos, int golsSofridos) {
        jogos++;
        golsPro += golsFeitos;
        golsContra += golsSofridos;
        if (golsFeitos > golsSofridos) {
            vitorias++;
        } else if (golsFeitos == golsSofridos) {
            empates++;
        } else {
            derrotas++;
        }
    }

    /** Saldo de gols: calculado, não armazenado. */
    public int getSaldo() {
        return golsPro - golsContra;
    }

    /** RN05: vitória vale 3 pontos, empate 1, derrota 0. */
    public int getPontos() {
        return PONTOS_VITORIA * vitorias + PONTOS_EMPATE * empates;
    }

    public Equipe getEquipe() { return equipe; }
    public int getJogos() { return jogos; }
    public int getVitorias() { return vitorias; }
    public int getEmpates() { return empates; }
    public int getDerrotas() { return derrotas; }
    public int getGolsPro() { return golsPro; }
    public int getGolsContra() { return golsContra; }
}
