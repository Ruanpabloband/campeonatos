package br.ufersa.campeonatos.repository;

import br.ufersa.campeonatos.model.Inscricao;
import br.ufersa.campeonatos.model.SituacaoInscricao;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {

    /** Carrega a equipe junto, porque a tela mostra o nome dela (open-in-view desligado). */
    @EntityGraph(attributePaths = "equipe")
    List<Inscricao> findByCampeonatoIdOrderByDataInscricao(Long campeonatoId);

    boolean existsByCampeonatoIdAndEquipeId(Long campeonatoId, Long equipeId);

    /** RN04 (Parte 5): quantidade de equipes aprovadas para o campeonato iniciar. */
    long countByCampeonatoIdAndSituacao(Long campeonatoId, SituacaoInscricao situacao);

    /** Usado para impedir a exclusão de uma equipe que já tem inscrição. */
    boolean existsByEquipeId(Long equipeId);
}
