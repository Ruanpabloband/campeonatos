package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.dto.LinhaClassificacao;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.model.Inscricao;
import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.model.SituacaoInscricao;
import br.ufersa.campeonatos.repository.InscricaoRepository;
import br.ufersa.campeonatos.repository.PartidaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Teste unitário do cálculo da classificação (RF07 / RN05), sem banco de dados:
 * os repositories são substituídos por mocks do Mockito.
 */
class ClassificacaoServiceTest {

    private static final long CAMPEONATO_ID = 1L;

    private InscricaoRepository inscricaoRepository;
    private PartidaRepository partidaRepository;
    private ClassificacaoService service;
    private Campeonato campeonato;
    private final List<Inscricao> aprovadas = new ArrayList<>();
    private final List<Partida> partidas = new ArrayList<>();

    @BeforeEach
    void preparar() {
        inscricaoRepository = mock(InscricaoRepository.class);
        partidaRepository = mock(PartidaRepository.class);
        when(inscricaoRepository.findByCampeonatoIdAndSituacaoOrderByDataInscricaoAscIdAsc(
                CAMPEONATO_ID, SituacaoInscricao.APROVADA)).thenReturn(aprovadas);
        when(partidaRepository.findByCampeonatoIdOrderByRodadaAscIdAsc(CAMPEONATO_ID)).thenReturn(partidas);
        service = new ClassificacaoService(inscricaoRepository, partidaRepository);

        campeonato = new Campeonato();
        campeonato.setId(CAMPEONATO_ID);
    }

    @Test
    void vitoriaEmpateEDerrotaSomam3_1_0() {
        Equipe a = equipe(1, "A");
        Equipe b = equipe(2, "B");
        Equipe c = equipe(3, "C");
        jogo(a, 2, 0, b); // A vence B
        jogo(a, 1, 1, c); // A empata com C

        List<LinhaClassificacao> tabela = service.calcular(CAMPEONATO_ID);

        LinhaClassificacao linhaA = linhaDe(tabela, "A");
        assertEquals(2, linhaA.getJogos());
        assertEquals(1, linhaA.getVitorias());
        assertEquals(1, linhaA.getEmpates());
        assertEquals(0, linhaA.getDerrotas());
        assertEquals(4, linhaA.getPontos()); // 3 + 1
        assertEquals(3, linhaA.getGolsPro());
        assertEquals(1, linhaA.getGolsContra());
        assertEquals(2, linhaA.getSaldo());

        assertEquals(1, linhaDe(tabela, "C").getPontos()); // empate
        assertEquals(0, linhaDe(tabela, "B").getPontos()); // derrota
        assertEquals(1, linhaDe(tabela, "B").getDerrotas());

        assertEquals(List.of("A", "C", "B"), nomes(tabela));
    }

    @Test
    void empateEmPontosEhDecididoPeloSaldo() {
        // "Alfa" viria antes pelo nome; quem decide é o saldo.
        Equipe alfa = equipe(1, "Alfa");
        Equipe beta = equipe(2, "Beta");
        Equipe c = equipe(3, "C");
        Equipe d = equipe(4, "D");
        jogo(alfa, 1, 0, c); // Alfa: 3 pontos, saldo +1
        jogo(beta, 3, 0, d); // Beta: 3 pontos, saldo +3

        List<LinhaClassificacao> tabela = service.calcular(CAMPEONATO_ID);

        assertEquals(3, linhaDe(tabela, "Alfa").getPontos());
        assertEquals(3, linhaDe(tabela, "Beta").getPontos());
        assertEquals(List.of("Beta", "Alfa"), nomes(tabela).subList(0, 2));
    }

    @Test
    void comSaldoIgualDecideOsGolsPro() {
        Equipe alfa = equipe(1, "Alfa");
        Equipe beta = equipe(2, "Beta");
        Equipe c = equipe(3, "C");
        Equipe d = equipe(4, "D");
        jogo(alfa, 2, 0, c); // Alfa: 3 pontos, saldo +2, 2 gols pró
        jogo(beta, 3, 1, d); // Beta: 3 pontos, saldo +2, 3 gols pró

        List<LinhaClassificacao> tabela = service.calcular(CAMPEONATO_ID);

        assertEquals(linhaDe(tabela, "Alfa").getSaldo(), linhaDe(tabela, "Beta").getSaldo());
        assertEquals(List.of("Beta", "Alfa"), nomes(tabela).subList(0, 2));
    }

    @Test
    void partidaAgendadaNaoConta() {
        Equipe a = equipe(1, "A");
        Equipe b = equipe(2, "B");
        partidas.add(new Partida(campeonato, 1, a, b)); // sem resultado

        List<LinhaClassificacao> tabela = service.calcular(CAMPEONATO_ID);

        for (LinhaClassificacao linha : tabela) {
            assertEquals(0, linha.getJogos());
            assertEquals(0, linha.getPontos());
        }
    }

    @Test
    void equipeAprovadaSemJogosApareceComZero() {
        Equipe a = equipe(1, "A");
        Equipe b = equipe(2, "B");
        equipe(3, "Sem jogos");
        jogo(a, 1, 0, b);

        List<LinhaClassificacao> tabela = service.calcular(CAMPEONATO_ID);

        assertEquals(3, tabela.size());
        LinhaClassificacao semJogos = linhaDe(tabela, "Sem jogos");
        assertEquals(0, semJogos.getJogos());
        assertEquals(0, semJogos.getPontos());
    }

    // ---------- auxiliares ----------

    /** Cria a equipe e a coloca como aprovada no campeonato. */
    private Equipe equipe(long id, String nome) {
        Equipe equipe = new Equipe();
        equipe.setId(id);
        equipe.setNome(nome);
        Inscricao inscricao = new Inscricao(campeonato, equipe);
        inscricao.aprovar();
        aprovadas.add(inscricao);
        return equipe;
    }

    /** Cria uma partida finalizada com o placar informado. */
    private void jogo(Equipe mandante, int golsMandante, int golsVisitante, Equipe visitante) {
        Partida partida = new Partida(campeonato, 1, mandante, visitante);
        partida.registrarResultado(golsMandante, golsVisitante);
        partidas.add(partida);
    }

    private LinhaClassificacao linhaDe(List<LinhaClassificacao> tabela, String nome) {
        return tabela.stream().filter(l -> l.getEquipe().getNome().equals(nome)).findFirst().orElseThrow();
    }

    private List<String> nomes(List<LinhaClassificacao> tabela) {
        return tabela.stream().map(l -> l.getEquipe().getNome()).toList();
    }
}
