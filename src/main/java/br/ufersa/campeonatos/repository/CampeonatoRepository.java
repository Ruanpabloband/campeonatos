package br.ufersa.campeonatos.repository;

import br.ufersa.campeonatos.model.Campeonato;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CampeonatoRepository extends JpaRepository<Campeonato, Long> {

    List<Campeonato> findAllByOrderByDataInicioDesc();
}
