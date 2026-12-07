package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Atleta;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.model.Inscricao;
import br.ufersa.campeonatos.model.SituacaoInscricao;
import br.ufersa.campeonatos.repository.AtletaRepository;
import br.ufersa.campeonatos.repository.InscricaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Teste unitário da inscrição (RF03, RF04) e das regras RN01, RN02 e RN03,
 * sem banco de dados: repositories e services vizinhos são mocks.
 */
class InscricaoServiceTest {

    private InscricaoRepository repository;
    private AtletaRepository atletaRepository;
    private InscricaoService service;
    private Campeonato campeonato;
    private Equipe equipe;

    @BeforeEach
    void preparar() {
        repository = mock(InscricaoRepository.class);
        atletaRepository = mock(AtletaRepository.class);
        CampeonatoService campeonatoService = mock(CampeonatoService.class);
        EquipeService equipeService = mock(EquipeService.class);
        service = new InscricaoService(repository, atletaRepository, campeonatoService, equipeService);

        campeonato = new Campeonato();
        campeonato.setId(1L);
        campeonato.setMinAtletasPorEquipe(2);
        campeonato.setMinEquipes(2);
        campeonato.abrirInscricoes();

        equipe = new Equipe();
        equipe.setId(10L);
        equipe.setNome("Equipe A");
        equipe.adicionarAtleta(atleta("Ana", "111"));
        equipe.adicionarAtleta(atleta("Bia", "222"));

        when(campeonatoService.buscarPorId(1L)).thenReturn(campeonato);
        when(equipeService.buscarPorId(10L)).thenReturn(equipe);
        when(atletaRepository.findAtletasEmConflito(anyLong(), anyLong(), anyCollection())).thenReturn(List.of());
        when(repository.saveAndFlush(any(Inscricao.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void inscreveComoPendenteQuandoTodasAsRegrasSaoAtendidas() {
        Inscricao inscricao = service.inscrever(1L, 10L);
        assertEquals(SituacaoInscricao.PENDENTE, inscricao.getSituacao());
        assertEquals(equipe, inscricao.getEquipe());
    }

    @Test
    void rn01RecusaQuandoInscricoesNaoEstaoAbertas() {
        Campeonato emPlanejamento = new Campeonato();
        emPlanejamento.setId(1L);
        emPlanejamento.setMinAtletasPorEquipe(1);
        CampeonatoService campeonatoService = mock(CampeonatoService.class);
        EquipeService equipeService = mock(EquipeService.class);
        when(campeonatoService.buscarPorId(1L)).thenReturn(emPlanejamento);
        when(equipeService.buscarPorId(10L)).thenReturn(equipe);
        InscricaoService outro = new InscricaoService(repository, atletaRepository, campeonatoService, equipeService);

        RegraNegocioException e = assertThrows(RegraNegocioException.class, () -> outro.inscrever(1L, 10L));
        assertTrue(e.getMessage().contains("não estão abertas"));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void rn02RecusaEquipeComMenosAtletasQueOMinimo() {
        campeonato.setMinAtletasPorEquipe(3);
        RegraNegocioException e = assertThrows(RegraNegocioException.class, () -> service.inscrever(1L, 10L));
        assertTrue(e.getMessage().contains("no mínimo 3"));
    }

    @Test
    void rn03RecusaAtletaJaInscritoPorOutraEquipe() {
        Equipe outra = new Equipe();
        outra.setNome("Equipe B");
        Atleta conflito = atleta("Ana", "111");
        outra.adicionarAtleta(conflito);
        when(atletaRepository.findAtletasEmConflito(anyLong(), anyLong(), anyCollection()))
                .thenReturn(List.of(conflito));

        RegraNegocioException e = assertThrows(RegraNegocioException.class, () -> service.inscrever(1L, 10L));
        assertTrue(e.getMessage().contains("Equipe B"));
    }

    @Test
    void recusaInscricaoDuplicada() {
        when(repository.existsByCampeonatoIdAndEquipeId(1L, 10L)).thenReturn(true);
        assertThrows(RegraNegocioException.class, () -> service.inscrever(1L, 10L));
    }

    @Test
    void duplicidadeDetectadaPeloBancoViraMensagemDeRegra() {
        when(repository.saveAndFlush(any(Inscricao.class)))
                .thenThrow(new DataIntegrityViolationException("unique"));
        RegraNegocioException e = assertThrows(RegraNegocioException.class, () -> service.inscrever(1L, 10L));
        assertTrue(e.getMessage().contains("já está inscrita"));
    }

    @Test
    void aprovarReverificaRn02() {
        Inscricao inscricao = new Inscricao(campeonato, equipe);
        when(repository.findById(5L)).thenReturn(Optional.of(inscricao));
        campeonato.setMinAtletasPorEquipe(5); // equipe "mudou" desde a inscrição

        assertThrows(RegraNegocioException.class, () -> service.aprovar(5L));
        assertTrue(inscricao.estaPendente());
    }

    @Test
    void naoAprovaDepoisQueOCampeonatoComecou() {
        Inscricao inscricao = new Inscricao(campeonato, equipe);
        when(repository.findById(5L)).thenReturn(Optional.of(inscricao));
        campeonato.iniciar(2, 0);

        assertThrows(RegraNegocioException.class, () -> service.aprovar(5L));
    }

    private Atleta atleta(String nome, String documento) {
        Atleta atleta = new Atleta();
        atleta.setNome(nome);
        atleta.setDocumento(documento);
        return atleta;
    }
}
