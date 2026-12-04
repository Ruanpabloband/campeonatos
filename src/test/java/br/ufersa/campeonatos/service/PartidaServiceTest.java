package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.repository.PartidaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Teste unitário da geração da tabela (RF05), sem banco de dados:
 * o PartidaRepository é substituído por um mock do Mockito.
 */
class PartidaServiceTest {

    private PartidaRepository repository;
    private PartidaService service;
    private Campeonato campeonato;

    @BeforeEach
    void preparar() {
        repository = mock(PartidaRepository.class);
        // saveAll devolve a própria lista recebida, como o repository real faria
        when(repository.saveAll(anyList())).thenAnswer(chamada -> chamada.getArgument(0));
        service = new PartidaService(repository);

        campeonato = new Campeonato();
        campeonato.setId(1L);
    }

    @ParameterizedTest(name = "{0} equipes")
    @ValueSource(ints = {4, 5})
    void cadaParDeEquipesSeEnfrentaExatamenteUmaVez(int n) {
        List<Partida> partidas = service.gerarTabela(campeonato, criarEquipes(n));

        // Quantidade de partidas = n(n-1)/2
        assertEquals(n * (n - 1) / 2, partidas.size());

        // Nenhum par repetido (A x B e B x A contam como o mesmo par)
        Set<Set<Long>> pares = new HashSet<>();
        for (Partida p : partidas) {
            assertNotEquals(p.getMandante().getId(), p.getVisitante().getId(), "equipe contra ela mesma");
            Set<Long> par = Set.of(p.getMandante().getId(), p.getVisitante().getId());
            assertTrue(pares.add(par), "par repetido: " + par);
        }
    }

    @ParameterizedTest(name = "{0} equipes")
    @ValueSource(ints = {4, 5})
    void nenhumaEquipeJogaDuasVezesNaMesmaRodada(int n) {
        List<Partida> partidas = service.gerarTabela(campeonato, criarEquipes(n));

        Map<Integer, List<Partida>> porRodada = partidas.stream()
                .collect(Collectors.groupingBy(Partida::getRodada));

        // n par: n-1 rodadas; n ímpar: n rodadas (por causa da folga)
        int rodadasEsperadas = (n % 2 == 0) ? n - 1 : n;
        assertEquals(rodadasEsperadas, porRodada.size());

        for (Map.Entry<Integer, List<Partida>> rodada : porRodada.entrySet()) {
            Set<Long> jogaram = new HashSet<>();
            for (Partida p : rodada.getValue()) {
                assertTrue(jogaram.add(p.getMandante().getId()), "equipe repetida na rodada " + rodada.getKey());
                assertTrue(jogaram.add(p.getVisitante().getId()), "equipe repetida na rodada " + rodada.getKey());
            }
            // n/2 jogos por rodada; com n ímpar, exatamente uma equipe folga
            assertEquals(n / 2, rodada.getValue().size());
            assertEquals(n % 2 == 0 ? n : n - 1, jogaram.size());
        }
    }

    @Test
    void naoGeraSeOCampeonatoJaTemPartidas() {
        when(repository.existsByCampeonatoId(anyLong())).thenReturn(true);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.gerarTabela(campeonato, criarEquipes(4)));
        assertEquals("As partidas deste campeonato já foram geradas.", erro.getMessage());
    }

    private List<Equipe> criarEquipes(int quantidade) {
        List<Equipe> equipes = new ArrayList<>();
        for (long i = 1; i <= quantidade; i++) {
            Equipe equipe = new Equipe();
            equipe.setId(i);
            equipe.setNome("Equipe " + i);
            equipes.add(equipe);
        }
        return equipes;
    }
}
