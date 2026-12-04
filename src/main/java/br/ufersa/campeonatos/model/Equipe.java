package br.ufersa.campeonatos.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Equipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome da equipe.")
    @Size(max = 100, message = "O nome pode ter no máximo 100 caracteres.")
    @Column(nullable = false, length = 100, unique = true)
    private String nome;

    @NotBlank(message = "Informe o nome do técnico.")
    @Size(max = 100, message = "O nome do técnico pode ter no máximo 100 caracteres.")
    @Column(nullable = false, length = 100)
    private String nomeTecnico;

    @Size(max = 60, message = "A cidade pode ter no máximo 60 caracteres.")
    @Column(length = 60)
    private String cidade;

    /**
     * Composição: o atleta só existe dentro da equipe.
     * cascade = ALL: salvar/excluir a equipe salva/exclui os atletas.
     * orphanRemoval = true: atleta retirado da lista é apagado do banco.
     */
    @OneToMany(mappedBy = "equipe", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("nome ASC")
    private List<Atleta> atletas = new ArrayList<>();

    // ---------- Comportamento ----------

    /** RN02: usada na inscrição (Parte 3) para comparar com o mínimo do campeonato. */
    public int quantidadeAtletas() {
        return atletas.size();
    }

    /** Mantém os dois lados da associação coerentes (lista da equipe e equipe do atleta). */
    public void adicionarAtleta(Atleta atleta) {
        atleta.setEquipe(this);
        atletas.add(atleta);
    }

    /** Com orphanRemoval, retirar da lista exclui o atleta do banco. */
    public void removerAtleta(Atleta atleta) {
        atletas.remove(atleta);
    }

    // ---------- Getters e setters ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getNomeTecnico() { return nomeTecnico; }
    public void setNomeTecnico(String nomeTecnico) { this.nomeTecnico = nomeTecnico; }

    public String getCidade() { return cidade; }
    public void setCidade(String cidade) { this.cidade = cidade; }

    /** Somente leitura: atletas entram e saem pelos métodos adicionarAtleta/removerAtleta. */
    public List<Atleta> getAtletas() { return Collections.unmodifiableList(atletas); }
}
