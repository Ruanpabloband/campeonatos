package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.repository.EquipeRepository;
import br.ufersa.campeonatos.repository.InscricaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** RF02: cadastrar, consultar, editar e excluir equipe. */
@Service
public class EquipeService {

    private final EquipeRepository repository;
    private final InscricaoRepository inscricaoRepository;

    public EquipeService(EquipeRepository repository, InscricaoRepository inscricaoRepository) {
        this.repository = repository;
        this.inscricaoRepository = inscricaoRepository;
    }

    @Transactional(readOnly = true)
    public List<Equipe> listar() {
        return repository.findAllByOrderByNomeAsc();
    }

    @Transactional(readOnly = true)
    public Equipe buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Equipe não encontrada."));
    }

    /** Equipe já com a lista de atletas carregada (tela de detalhes). */
    @Transactional(readOnly = true)
    public Equipe buscarComAtletas(Long id) {
        return repository.findComAtletasById(id)
                .orElseThrow(() -> new RegraNegocioException("Equipe não encontrada."));
    }

    @Transactional
    public Equipe cadastrar(Equipe equipe) {
        validarNomeUnico(equipe.getNome(), null);
        equipe.setId(null); // garante que é um novo registro
        return repository.save(equipe);
    }

    @Transactional
    public Equipe editar(Long id, Equipe dados) {
        Equipe existente = buscarPorId(id);
        // Valida ANTES de alterar a entidade: a consulta faria o Hibernate gravar
        // as alterações pendentes e o banco recusaria o nome duplicado.
        validarNomeUnico(dados.getNome(), id);
        existente.setNome(dados.getNome());
        existente.setNomeTecnico(dados.getNomeTecnico());
        existente.setCidade(dados.getCidade());
        return existente; // salvo automaticamente ao fim da transação (entidade gerenciada)
    }

    /** Composição: os atletas da equipe são excluídos junto (cascade + orphanRemoval). */
    @Transactional
    public void excluir(Long id) {
        Equipe equipe = buscarPorId(id);
        // A inscrição guarda o histórico da equipe no campeonato; apagar a equipe a deixaria órfã.
        if (inscricaoRepository.existsByEquipeId(id)) {
            throw new RegraNegocioException(
                    "A equipe " + equipe.getNome() + " tem inscrição em campeonato e não pode ser excluída.");
        }
        repository.delete(equipe);
    }

    /** idAtual = null no cadastro; na edição, a própria equipe não conta como repetida. */
    private void validarNomeUnico(String nome, Long idAtual) {
        repository.findByNomeIgnoreCase(nome)
                .filter(outra -> !outra.getId().equals(idAtual))
                .ifPresent(outra -> {
                    throw new RegraNegocioException("Já existe uma equipe com esse nome.");
                });
    }
}
