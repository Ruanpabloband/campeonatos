package br.ufersa.campeonatos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * O documento é único dentro da mesma equipe. A mesma pessoa pode estar
 * em equipes diferentes; a RN03 é verificada na inscrição (Parte 3).
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"equipe_id", "documento"}))
public class Atleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome do atleta.")
    @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nome;

    /** CPF ou matrícula. */
    @NotBlank(message = "Informe o documento (CPF ou matrícula).")
    @Size(max = 20, message = "O documento pode ter no máximo 20 caracteres.")
    @Column(nullable = false, length = 20)
    private String documento;

    @Past(message = "A data de nascimento deve ser anterior a hoje.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dataNascimento;

    @Min(value = 0, message = "O número da camisa deve estar entre 0 e 99.")
    @Max(value = 99, message = "O número da camisa deve estar entre 0 e 99.")
    private Integer numeroCamisa;

    /** LAZY: a equipe só é lida do banco quando for usada. */
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    // ---------- Getters e setters ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }

    public LocalDate getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(LocalDate dataNascimento) { this.dataNascimento = dataNascimento; }

    public Integer getNumeroCamisa() { return numeroCamisa; }
    public void setNumeroCamisa(Integer numeroCamisa) { this.numeroCamisa = numeroCamisa; }

    public Equipe getEquipe() { return equipe; }

    /** Visível só no pacote model: quem liga o atleta à equipe é Equipe.adicionarAtleta(). */
    void setEquipe(Equipe equipe) { this.equipe = equipe; }
}
