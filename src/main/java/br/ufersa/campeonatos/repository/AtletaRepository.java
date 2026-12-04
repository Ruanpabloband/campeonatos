package br.ufersa.campeonatos.repository;

import br.ufersa.campeonatos.model.Atleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AtletaRepository extends JpaRepository<Atleta, Long> {

    /** Garante que o atleta pertence à equipe informada na URL. */
    Optional<Atleta> findByIdAndEquipeId(Long id, Long equipeId);

    Optional<Atleta> findByEquipeIdAndDocumento(Long equipeId, String documento);

    Optional<Atleta> findByEquipeIdAndNumeroCamisa(Long equipeId, Integer numeroCamisa);
}
