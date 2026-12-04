package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.model.Inscricao;
import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.model.SituacaoInscricao;
import br.ufersa.campeonatos.repository.CampeonatoRepository;
import br.ufersa.campeonatos.repository.InscricaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * RF01: cadastrar, consultar, editar e excluir campeonato,
 * incluindo a alteração da situação (abrir inscrições, iniciar e cancelar).
 * "Encerrar" entra na Parte 5 (RN06).
 *
 * Usa InscricaoRepository (e não InscricaoService) porque InscricaoService
 * já depende deste service: assim não há dependência circular.
 */
@Service
public class CampeonatoService {

    private final CampeonatoRepository repository;
    private final InscricaoRepository inscricaoRepository;
    private final PartidaService partidaService;

    public CampeonatoService(CampeonatoRepository repository,
                             InscricaoRepository inscricaoRepository,
                             PartidaService partidaService) {
        this.repository = repository;
        this.inscricaoRepository = inscricaoRepository;
        this.partidaService = partidaService;
    }

    @Transactional(readOnly = true)
    public List<Campeonato> listar() {
        return repository.findAllByOrderByDataInicioDesc();
    }

    @Transactional(readOnly = true)
    public Campeonato buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Campeonato não encontrado."));
    }

    @Transactional
    public Campeonato cadastrar(Campeonato campeonato) {
        campeonato.setId(null); // garante que é um novo registro
        return repository.save(campeonato);
    }

    @Transactional
    public Campeonato editar(Long id, Campeonato dados) {
        Campeonato existente = buscarPorId(id);
        if (!existente.podeSerEditado()) {
            throw new RegraNegocioException(
                    "Campeonato em andamento, encerrado ou cancelado não pode ser editado.");
        }
        existente.setNome(dados.getNome());
        existente.setModalidade(dados.getModalidade());
        existente.setDataInicio(dados.getDataInicio());
        existente.setMinAtletasPorEquipe(dados.getMinAtletasPorEquipe());
        existente.setMinEquipes(dados.getMinEquipes());
        return existente; // salvo automaticamente ao fim da transação (entidade gerenciada)
    }

    @Transactional
    public void excluir(Long id) {
        Campeonato campeonato = buscarPorId(id);
        if (!campeonato.podeSerExcluido()) {
            throw new RegraNegocioException(
                    "Só é possível excluir um campeonato em planejamento. Use \"Cancelar\" nos demais casos.");
        }
        repository.delete(campeonato);
    }

    @Transactional
    public void abrirInscricoes(Long id) {
        buscarPorId(id).abrirInscricoes();
    }

    /**
     * RN04 + RF05: inicia o campeonato e gera a tabela, numa única transação.
     * Se a geração falhar, a exceção desfaz tudo e o campeonato continua
     * com as inscrições abertas.
     */
    @Transactional
    public List<Partida> iniciar(Long id) {
        Campeonato campeonato = buscarPorId(id);
        long aprovadas = inscricaoRepository.countByCampeonatoIdAndSituacao(id, SituacaoInscricao.APROVADA);
        long pendentes = inscricaoRepository.countByCampeonatoIdAndSituacao(id, SituacaoInscricao.PENDENTE);
        campeonato.iniciar(aprovadas, pendentes);

        List<Equipe> equipes = inscricaoRepository
                .findByCampeonatoIdAndSituacaoOrderByDataInscricao(id, SituacaoInscricao.APROVADA)
                .stream()
                .map(Inscricao::getEquipe)
                .toList();
        return partidaService.gerarTabela(campeonato, equipes);
    }

    @Transactional
    public void cancelar(Long id) {
        buscarPorId(id).cancelar();
    }
}
