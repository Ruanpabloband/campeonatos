package br.ufersa.campeonatos.model;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
public class Campeonato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome do campeonato.")
    @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nome;

    @NotBlank(message = "Informe a modalidade (ex.: Futsal).")
    @Size(max = 50, message = "A modalidade pode ter no máximo 50 caracteres.")
    @Column(nullable = false, length = 50)
    private String modalidade;

    @NotNull(message = "Informe a data de início.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataInicio;

    /** RN02: número mínimo de atletas que uma equipe precisa ter para se inscrever. */
    @NotNull(message = "Informe o mínimo de atletas por equipe.")
    @Min(value = 1, message = "O mínimo de atletas por equipe é 1.")
    private Integer minAtletasPorEquipe;

    /** RN04: número mínimo de equipes aprovadas para o campeonato iniciar. */
    @NotNull(message = "Informe o mínimo de equipes.")
    @Min(value = 2, message = "Um campeonato precisa de pelo menos 2 equipes.")
    private Integer minEquipes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SituacaoCampeonato situacao = SituacaoCampeonato.EM_PLANEJAMENTO;

    // ---------- Comportamento (regras de estado ficam na própria entidade) ----------

    /** Edição permitida apenas antes de o campeonato começar. */
    public boolean podeSerEditado() {
        return situacao == SituacaoCampeonato.EM_PLANEJAMENTO
                || situacao == SituacaoCampeonato.INSCRICOES_ABERTAS;
    }

    /** Exclusão permitida apenas em planejamento (ainda não há inscrições). */
    public boolean podeSerExcluido() {
        return situacao == SituacaoCampeonato.EM_PLANEJAMENTO;
    }

    /** Transição: Em planejamento -> Inscrições abertas. */
    public void abrirInscricoes() {
        if (situacao != SituacaoCampeonato.EM_PLANEJAMENTO) {
            throw new RegraNegocioException(
                    "Só é possível abrir inscrições de um campeonato em planejamento.");
        }
        situacao = SituacaoCampeonato.INSCRICOES_ABERTAS;
    }

    /**
     * Transição: Inscrições abertas -> Em andamento.
     * RN04: exige o mínimo de equipes aprovadas e nenhuma inscrição pendente.
     * As contagens vêm do service, que consulta o banco.
     */
    public void iniciar(long equipesAprovadas, long inscricoesPendentes) {
        if (situacao != SituacaoCampeonato.INSCRICOES_ABERTAS) {
            throw new RegraNegocioException(
                    "Só é possível iniciar um campeonato com as inscrições abertas.");
        }
        if (inscricoesPendentes > 0) {
            throw new RegraNegocioException(
                    "Há inscrições pendentes: aprove ou recuse antes de iniciar.");
        }
        if (equipesAprovadas < minEquipes) {
            throw new RegraNegocioException(
                    "O campeonato precisa de no mínimo " + minEquipes + " equipes aprovadas para iniciar"
                            + " (aprovadas: " + equipesAprovadas + ").");
        }
        situacao = SituacaoCampeonato.EM_ANDAMENTO;
    }

    /**
     * Transição: Em andamento -> Encerrado.
     * RN06: só encerra quando todas as partidas tiverem resultado.
     * A contagem vem do service, que consulta o banco.
     */
    public void encerrar(long partidasNaoFinalizadas) {
        if (situacao != SituacaoCampeonato.EM_ANDAMENTO) {
            throw new RegraNegocioException("Só é possível encerrar um campeonato em andamento.");
        }
        if (partidasNaoFinalizadas > 0) {
            throw new RegraNegocioException(
                    "Ainda há " + partidasNaoFinalizadas + " partida(s) sem resultado.");
        }
        situacao = SituacaoCampeonato.ENCERRADO;
    }

    public boolean estaEncerrado() {
        return situacao == SituacaoCampeonato.ENCERRADO;
    }

    /** RF06: resultados só podem ser registrados com o campeonato em andamento. */
    public boolean estaEmAndamento() {
        return situacao == SituacaoCampeonato.EM_ANDAMENTO;
    }

    /** Transição: qualquer estado anterior ao encerramento -> Cancelado. */
    public void cancelar() {
        if (situacao == SituacaoCampeonato.ENCERRADO || situacao == SituacaoCampeonato.CANCELADO) {
            throw new RegraNegocioException(
                    "Um campeonato encerrado ou já cancelado não pode ser cancelado.");
        }
        situacao = SituacaoCampeonato.CANCELADO;
    }

    /** RN01: usada pela inscrição (Parte 3). */
    public boolean aceitaInscricoes() {
        return situacao == SituacaoCampeonato.INSCRICOES_ABERTAS;
    }

    // ---------- Getters e setters ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getModalidade() { return modalidade; }
    public void setModalidade(String modalidade) { this.modalidade = modalidade; }

    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }

    public Integer getMinAtletasPorEquipe() { return minAtletasPorEquipe; }
    public void setMinAtletasPorEquipe(Integer minAtletasPorEquipe) { this.minAtletasPorEquipe = minAtletasPorEquipe; }

    public Integer getMinEquipes() { return minEquipes; }
    public void setMinEquipes(Integer minEquipes) { this.minEquipes = minEquipes; }

    /** Sem setter público: a situação só muda pelos métodos de transição acima. */
    public SituacaoCampeonato getSituacao() { return situacao; }
}
