package br.ufersa.campeonatos.model;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Transições de estado do campeonato (diagrama de estados), RN04 e RN06. */
class CampeonatoTest {

    private Campeonato campeonato;

    @BeforeEach
    void preparar() {
        campeonato = new Campeonato();
        campeonato.setMinEquipes(4);
    }

    @Test
    void cicloCompletoPlanejamentoAteEncerrado() {
        assertEquals(SituacaoCampeonato.EM_PLANEJAMENTO, campeonato.getSituacao());
        assertTrue(campeonato.podeSerExcluido());

        campeonato.abrirInscricoes();
        assertTrue(campeonato.aceitaInscricoes());
        assertTrue(campeonato.podeSerEditado());
        assertFalse(campeonato.podeSerExcluido());

        campeonato.iniciar(4, 0);
        assertTrue(campeonato.estaEmAndamento());
        assertFalse(campeonato.podeSerEditado());

        campeonato.encerrar(0);
        assertTrue(campeonato.estaEncerrado());
    }

    @Test
    void naoAbreInscricoesDuasVezes() {
        campeonato.abrirInscricoes();
        assertThrows(RegraNegocioException.class, campeonato::abrirInscricoes);
    }

    @Test
    void rn04NaoIniciaComMenosEquipesQueOMinimo() {
        campeonato.abrirInscricoes();
        assertThrows(RegraNegocioException.class, () -> campeonato.iniciar(3, 0));
        assertEquals(SituacaoCampeonato.INSCRICOES_ABERTAS, campeonato.getSituacao());
    }

    @Test
    void rn04NaoIniciaComInscricaoPendente() {
        campeonato.abrirInscricoes();
        assertThrows(RegraNegocioException.class, () -> campeonato.iniciar(5, 1));
    }

    @Test
    void naoIniciaEmPlanejamento() {
        assertThrows(RegraNegocioException.class, () -> campeonato.iniciar(4, 0));
    }

    @Test
    void rn06NaoEncerraComPartidaSemResultado() {
        campeonato.abrirInscricoes();
        campeonato.iniciar(4, 0);
        assertThrows(RegraNegocioException.class, () -> campeonato.encerrar(2));
        assertTrue(campeonato.estaEmAndamento());
    }

    @Test
    void cancelaAntesDeEncerrarMasNaoDepois() {
        campeonato.abrirInscricoes();
        campeonato.cancelar();
        assertEquals(SituacaoCampeonato.CANCELADO, campeonato.getSituacao());
        assertThrows(RegraNegocioException.class, campeonato::cancelar);

        Campeonato encerrado = new Campeonato();
        encerrado.setMinEquipes(2);
        encerrado.abrirInscricoes();
        encerrado.iniciar(2, 0);
        encerrado.encerrar(0);
        assertThrows(RegraNegocioException.class, encerrado::cancelar);
    }

    @Test
    void inscricaoSoMudaQuandoPendente() {
        Inscricao inscricao = new Inscricao(campeonato, new Equipe());
        assertTrue(inscricao.estaPendente());
        inscricao.aprovar();
        assertEquals(SituacaoInscricao.APROVADA, inscricao.getSituacao());
        assertThrows(RegraNegocioException.class, inscricao::recusar);
    }
}
