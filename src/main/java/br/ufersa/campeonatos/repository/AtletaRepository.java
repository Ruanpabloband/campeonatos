package br.ufersa.campeonatos.repository;

import br.ufersa.campeonatos.model.Atleta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AtletaRepository extends JpaRepository<Atleta, Long> {

    /** Garante que o atleta pertence à equipe informada na URL. */
    Optional<Atleta> findByIdAndEquipeId(Long id, Long equipeId);

    Optional<Atleta> findByEquipeIdAndDocumento(Long equipeId, String documento);

    Optional<Atleta> findByEquipeIdAndNumeroCamisa(Long equipeId, Integer numeroCamisa);

    /**
     * RN03: um atleta não pode jogar por duas equipes no mesmo campeonato.
     * Retorna os atletas de OUTRAS equipes, com inscrição pendente ou aprovada
     * no campeonato, cujo documento está na lista informada.
     * Inscrições recusadas não contam.
     *
     * Fica neste repository porque retorna Atleta: num repository de outra
     * entidade, o Spring Data trataria o retorno como projeção (DTO) e a
     * consulta falharia.
     */
    @Query("""
            select a from Atleta a
              join fetch a.equipe e
             where e.id <> :equipeId
               and a.documento in :documentos
               and exists (select i from Inscricao i
                            where i.equipe = e
                              and i.campeonato.id = :campeonatoId
                              and i.situacao in (br.ufersa.campeonatos.model.SituacaoInscricao.PENDENTE,
                                                 br.ufersa.campeonatos.model.SituacaoInscricao.APROVADA))
             order by a.nome
            """)
    List<Atleta> findAtletasEmConflito(@Param("campeonatoId") Long campeonatoId,
                                       @Param("equipeId") Long equipeId,
                                       @Param("documentos") Collection<String> documentos);
}
