package br.ufersa.campeonatos.repository;

import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.model.SituacaoPartida;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartidaRepository extends JpaRepository<Partida, Long> {

    /** Carrega mandante e visitante junto, porque a tela mostra os nomes (open-in-view desligado). */
    @EntityGraph(attributePaths = {"mandante", "visitante"})
    List<Partida> findByCampeonatoIdOrderByRodadaAscIdAsc(Long campeonatoId);

    boolean existsByCampeonatoId(Long campeonatoId);

    /** RN06 (Parte 5): o campeonato só encerra quando todas as partidas estiverem finalizadas. */
    long countByCampeonatoIdAndSituacao(Long campeonatoId, SituacaoPartida situacao);
}
