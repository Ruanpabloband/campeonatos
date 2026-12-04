package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.repository.PartidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * RF05: gerar a tabela todos contra todos.
 * RF06: registrar o resultado de uma partida.
 *
 * Não depende de outros services, para que CampeonatoService possa
 * usá-lo sem criar dependência circular.
 */
@Service
public class PartidaService {

    private final PartidaRepository repository;

    public PartidaService(PartidaRepository repository) {
        this.repository = repository;
    }

    /** Partidas do campeonato agrupadas por rodada, na ordem 1, 2, 3... */
    @Transactional(readOnly = true)
    public Map<Integer, List<Partida>> listarPorRodada(Long campeonatoId) {
        return repository.findByCampeonatoIdOrderByRodadaAscIdAsc(campeonatoId).stream()
                .collect(Collectors.groupingBy(Partida::getRodada, LinkedHashMap::new, Collectors.toList()));
    }

    @Transactional(readOnly = true)
    public Partida buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Partida não encontrada."));
    }

    /**
     * RF05: tabela todos contra todos em turno único, pelo método do círculo.
     *
     * - Com n ímpar, entra uma "folga" (null); quem enfrenta a folga não joga na rodada.
     * - Com n (já par) posições: n-1 rodadas, n/2 jogos por rodada.
     * - Em cada rodada, a posição i joga contra a posição n-1-i (pontas para o centro).
     * - Depois de cada rodada, a primeira equipe fica fixa e as outras giram uma posição.
     * - O mando de campo alterna entre as rodadas.
     * Assim cada par de equipes se enfrenta exatamente uma vez.
     *
     * Exemplo com A, B, C, D:
     *   Rodada 1: [A B C D] -> A x D, B x C
     *   Rodada 2: [A D B C] -> C x A, B x D  (mando invertido)
     *   Rodada 3: [A C D B] -> A x B, C x D
     */
    @Transactional
    public List<Partida> gerarTabela(Campeonato campeonato, List<Equipe> equipes) {
        if (repository.existsByCampeonatoId(campeonato.getId())) {
            throw new RegraNegocioException("As partidas deste campeonato já foram geradas.");
        }
        if (equipes.size() < 2) {
            throw new RegraNegocioException("São necessárias pelo menos 2 equipes para gerar a tabela.");
        }

        List<Equipe> posicoes = new ArrayList<>(equipes);
        if (posicoes.size() % 2 != 0) {
            posicoes.add(null); // folga
        }
        int n = posicoes.size();

        List<Partida> partidas = new ArrayList<>();
        for (int rodada = 1; rodada <= n - 1; rodada++) {
            for (int i = 0; i < n / 2; i++) {
                Equipe a = posicoes.get(i);
                Equipe b = posicoes.get(n - 1 - i);
                if (a == null || b == null) {
                    continue; // jogo contra a folga não existe
                }
                boolean inverterMando = rodada % 2 == 0;
                partidas.add(inverterMando
                        ? new Partida(campeonato, rodada, b, a)
                        : new Partida(campeonato, rodada, a, b));
            }
            // Gira: a última posição passa para a segunda; a primeira fica fixa.
            posicoes.add(1, posicoes.remove(n - 1));
        }
        return repository.saveAll(partidas);
    }

    /** RF06: registra o placar. O campeonato precisa estar em andamento. */
    @Transactional
    public Partida registrarResultado(Long partidaId, Integer golsMandante, Integer golsVisitante) {
        Partida partida = buscarPorId(partidaId);
        if (!partida.getCampeonato().estaEmAndamento()) {
            throw new RegraNegocioException("Só é possível registrar resultados com o campeonato em andamento.");
        }
        if (golsMandante == null || golsVisitante == null) {
            throw new RegraNegocioException("Informe os gols das duas equipes.");
        }
        partida.registrarResultado(golsMandante, golsVisitante);
        return partida; // salvo automaticamente ao fim da transação (entidade gerenciada)
    }
}
