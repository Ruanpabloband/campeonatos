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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

/**
 * Inscrição de uma equipe em um campeonato (RF03), aprovada ou recusada
 * pelo organizador (RF04). Uma equipe se inscreve no máximo uma vez
 * em cada campeonato.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"campeonato_id", "equipe_id"}))
public class Inscricao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "campeonato_id")
    private Campeonato campeonato;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    @Column(nullable = false)
    private LocalDateTime dataInscricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SituacaoInscricao situacao;

    /** Exigido pelo JPA. */
    protected Inscricao() {
    }

    /** Toda inscrição nasce pendente, com a data e hora do momento da criação. */
    public Inscricao(Campeonato campeonato, Equipe equipe) {
        this.campeonato = campeonato;
        this.equipe = equipe;
        this.dataInscricao = LocalDateTime.now();
        this.situacao = SituacaoInscricao.PENDENTE;
    }

    // ---------- Comportamento (transições de estado) ----------

    /** Transição: Pendente -> Aprovada. */
    public void aprovar() {
        exigirPendente();
        situacao = SituacaoInscricao.APROVADA;
    }

    /** Transição: Pendente -> Recusada. */
    public void recusar() {
        exigirPendente();
        situacao = SituacaoInscricao.RECUSADA;
    }

    public boolean estaPendente() {
        return situacao == SituacaoInscricao.PENDENTE;
    }

    private void exigirPendente() {
        if (!estaPendente()) {
            throw new RegraNegocioException(
                    "Esta inscrição já foi " + situacao.getDescricao().toLowerCase() + " e não pode mais ser alterada.");
        }
    }

    // ---------- Getters (sem setters: os dados só mudam pelo construtor e pelas transições) ----------

    public Long getId() { return id; }
    public Campeonato getCampeonato() { return campeonato; }
    public Equipe getEquipe() { return equipe; }
    public LocalDateTime getDataInscricao() { return dataInscricao; }
    public SituacaoInscricao getSituacao() { return situacao; }
}
