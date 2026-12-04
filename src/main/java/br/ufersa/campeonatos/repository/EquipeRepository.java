package br.ufersa.campeonatos.repository;

import br.ufersa.campeonatos.model.Equipe;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EquipeRepository extends JpaRepository<Equipe, Long> {

    /**
     * @EntityGraph carrega os atletas na mesma consulta. Necessário porque
     * open-in-view está desligado e a tela usa quantidadeAtletas().
     */
    @EntityGraph(attributePaths = "atletas")
    List<Equipe> findAllByOrderByNomeAsc();

    @EntityGraph(attributePaths = "atletas")
    Optional<Equipe> findComAtletasById(Long id);

    Optional<Equipe> findByNomeIgnoreCase(String nome);
}
