package br.ufersa.campeonatos.model;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Partida da tabela todos contra todos (RF05). O resultado é registrado
 * uma única vez (RF06); os gols ficam nulos até lá.
 */
@Entity
public class Partida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "campeonato_id")
    private Campeonato campeonato;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "mandante_id")
    private Equipe mandante;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "visitante_id")
    private Equipe visitante;

    @Column(nullable = false)
    private int rodada;

    private Integer golsMandante;

    private Integer golsVisitante;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoPartida situacao;

    /** Exigido pelo JPA. */
    protected Partida() {
    }

    /** Toda partida nasce agendada e sem placar. */
    public Partida(Campeonato campeonato, int rodada, Equipe mandante, Equipe visitante) {
        if (mandante == visitante) {
            throw new IllegalArgumentException("Uma equipe não pode jogar contra si mesma.");
        }
        this.campeonato = campeonato;
        this.rodada = rodada;
        this.mandante = mandante;
        this.visitante = visitante;
        this.situacao = SituacaoPartida.AGENDADA;
    }

    // ---------- Comportamento (transição de estado) ----------

    /** RF06 / Transição: Agendada -> Finalizada. */
    public void registrarResultado(int golsMandante, int golsVisitante) {
        if (situacao != SituacaoPartida.AGENDADA) {
            throw new RegraNegocioException("O resultado desta partida já foi registrado.");
        }
        if (golsMandante < 0 || golsVisitante < 0) {
            throw new RegraNegocioException("O número de gols não pode ser negativo.");
        }
        this.golsMandante = golsMandante;
        this.golsVisitante = golsVisitante;
        this.situacao = SituacaoPartida.FINALIZADA;
    }

    public boolean estaAgendada() {
        return situacao == SituacaoPartida.AGENDADA;
    }

    // ---------- Getters (sem setters: os dados só mudam pelo construtor e pela transição) ----------

    public Long getId() { return id; }
    public Campeonato getCampeonato() { return campeonato; }
    public Equipe getMandante() { return mandante; }
    public Equipe getVisitante() { return visitante; }
    public int getRodada() { return rodada; }
    public Integer getGolsMandante() { return golsMandante; }
    public Integer getGolsVisitante() { return golsVisitante; }
    public SituacaoPartida getSituacao() { return situacao; }
}
