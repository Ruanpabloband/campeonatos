package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Atleta;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.model.Inscricao;
import br.ufersa.campeonatos.model.SituacaoInscricao;
import br.ufersa.campeonatos.repository.AtletaRepository;
import br.ufersa.campeonatos.repository.InscricaoRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * RF03: inscrever equipe em campeonato (RN01, RN02, RN03).
 * RF04: aprovar ou recusar inscrição.
 */
@Service
public class InscricaoService {

    private final InscricaoRepository repository;
    private final AtletaRepository atletaRepository;
    private final CampeonatoService campeonatoService;
    private final EquipeService equipeService;

    public InscricaoService(InscricaoRepository repository,
                            AtletaRepository atletaRepository,
                            CampeonatoService campeonatoService,
                            EquipeService equipeService) {
        this.repository = repository;
        this.atletaRepository = atletaRepository;
        this.campeonatoService = campeonatoService;
        this.equipeService = equipeService;
    }

    @Transactional(readOnly = true)
    public List<Inscricao> listarPorCampeonato(Long campeonatoId) {
        return repository.findByCampeonatoIdOrderByDataInscricao(campeonatoId);
    }

    @Transactional(readOnly = true)
    public long contarAprovadas(Long campeonatoId) {
        return repository.countByCampeonatoIdAndSituacao(campeonatoId, SituacaoInscricao.APROVADA);
    }

    @Transactional(readOnly = true)
    public Inscricao buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Inscrição não encontrada."));
    }

    /** RF03: verifica RN01, RN02, RN03 e duplicidade, nesta ordem. */
    @Transactional
    public Inscricao inscrever(Long campeonatoId, Long equipeId) {
        Campeonato campeonato = campeonatoService.buscarPorId(campeonatoId);
        Equipe equipe = equipeService.buscarPorId(equipeId);

        // RN01
        if (!campeonato.aceitaInscricoes()) {
            throw new RegraNegocioException("As inscrições deste campeonato não estão abertas.");
        }

        // RN02 e RN03
        verificarRequisitosDaEquipe(campeonato, equipe);

        // Duplicidade (também garantida no banco pela @UniqueConstraint)
        if (repository.existsByCampeonatoIdAndEquipeId(campeonatoId, equipeId)) {
            throw new RegraNegocioException(
                    "A equipe " + equipe.getNome() + " já está inscrita neste campeonato.");
        }

        try {
            // saveAndFlush: se outra requisição inscreveu a mesma equipe ao mesmo tempo,
            // a @UniqueConstraint falha aqui e vira mensagem amigável em vez de erro 500.
            return repository.saveAndFlush(new Inscricao(campeonato, equipe));
        } catch (DataIntegrityViolationException e) {
            throw new RegraNegocioException(
                    "A equipe " + equipe.getNome() + " já está inscrita neste campeonato.");
        }
    }

    /** RF04: aprova a inscrição. RN02 e RN03 são verificadas de novo, pois a equipe pode ter mudado. */
    @Transactional
    public Inscricao aprovar(Long inscricaoId) {
        Inscricao inscricao = buscarPorId(inscricaoId);
        exigirInscricoesAbertas(inscricao.getCampeonato());
        // Se a inscrição não estiver pendente, aprovar() já recusa com a mensagem certa.
        if (inscricao.estaPendente()) {
            verificarRequisitosDaEquipe(inscricao.getCampeonato(), inscricao.getEquipe());
        }
        inscricao.aprovar();
        return inscricao; // salvo automaticamente ao fim da transação (entidade gerenciada)
    }

    /** RF04: recusa a inscrição. */
    @Transactional
    public Inscricao recusar(Long inscricaoId) {
        Inscricao inscricao = buscarPorId(inscricaoId);
        exigirInscricoesAbertas(inscricao.getCampeonato());
        inscricao.recusar();
        return inscricao;
    }

    // ---------- Regras compartilhadas por inscrever() e aprovar() ----------

    private void exigirInscricoesAbertas(Campeonato campeonato) {
        if (!campeonato.aceitaInscricoes()) {
            throw new RegraNegocioException(
                    "Só é possível aprovar ou recusar inscrições enquanto as inscrições do campeonato estão abertas.");
        }
    }

    private void verificarRequisitosDaEquipe(Campeonato campeonato, Equipe equipe) {
        // RN02: a equipe precisa ter o mínimo de atletas exigido pelo campeonato.
        int quantidade = equipe.quantidadeAtletas();
        if (quantidade < campeonato.getMinAtletasPorEquipe()) {
            throw new RegraNegocioException(
                    "A equipe " + equipe.getNome() + " tem " + quantidade + " atleta(s), mas o campeonato exige no mínimo "
                            + campeonato.getMinAtletasPorEquipe() + ".");
        }

        // RN03: nenhum atleta da equipe pode estar em outra equipe inscrita no mesmo campeonato.
        List<String> documentos = equipe.getAtletas().stream()
                .map(Atleta::getDocumento)
                .toList();
        List<Atleta> conflitos = atletaRepository.findAtletasEmConflito(campeonato.getId(), equipe.getId(), documentos);
        if (!conflitos.isEmpty()) {
            Atleta conflito = conflitos.get(0);
            throw new RegraNegocioException(
                    "O atleta " + conflito.getNome() + " (documento " + conflito.getDocumento()
                            + ") já está inscrito neste campeonato pela equipe " + conflito.getEquipe().getNome() + ".");
        }
    }
}
