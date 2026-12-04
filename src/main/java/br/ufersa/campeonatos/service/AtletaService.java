package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Atleta;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.repository.AtletaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * RF02: cadastrar, editar e excluir atleta de uma equipe.
 * Documento e número da camisa não se repetem dentro da mesma equipe.
 */
@Service
public class AtletaService {

    private final AtletaRepository repository;
    private final EquipeService equipeService;

    public AtletaService(AtletaRepository repository, EquipeService equipeService) {
        this.repository = repository;
        this.equipeService = equipeService;
    }

    @Transactional(readOnly = true)
    public Atleta buscarPorId(Long equipeId, Long id) {
        return repository.findByIdAndEquipeId(id, equipeId)
                .orElseThrow(() -> new RegraNegocioException("Atleta não encontrado nesta equipe."));
    }

    @Transactional
    public void adicionar(Long equipeId, Atleta atleta) {
        Equipe equipe = equipeService.buscarPorId(equipeId);
        validarUnicidade(equipeId, atleta, null);
        atleta.setId(null); // garante que é um novo registro
        equipe.adicionarAtleta(atleta); // salvo por cascata ao fim da transação
    }

    @Transactional
    public void editar(Long equipeId, Long id, Atleta dados) {
        Atleta existente = buscarPorId(equipeId, id);
        // Valida ANTES de alterar a entidade (mesmo motivo de EquipeService.editar).
        validarUnicidade(equipeId, dados, id);
        existente.setNome(dados.getNome());
        existente.setDocumento(dados.getDocumento());
        existente.setDataNascimento(dados.getDataNascimento());
        existente.setNumeroCamisa(dados.getNumeroCamisa());
    }

    @Transactional
    public void excluir(Long equipeId, Long id) {
        Atleta atleta = buscarPorId(equipeId, id);
        atleta.getEquipe().removerAtleta(atleta); // orphanRemoval apaga do banco
    }

    /** idAtual = null no cadastro; na edição, o próprio atleta não conta como repetido. */
    private void validarUnicidade(Long equipeId, Atleta atleta, Long idAtual) {
        repository.findByEquipeIdAndDocumento(equipeId, atleta.getDocumento())
                .filter(outro -> !outro.getId().equals(idAtual))
                .ifPresent(outro -> {
                    throw new RegraNegocioException(
                            "Já existe um atleta com o documento " + atleta.getDocumento() + " nesta equipe.");
                });

        if (atleta.getNumeroCamisa() != null) {
            repository.findByEquipeIdAndNumeroCamisa(equipeId, atleta.getNumeroCamisa())
                    .filter(outro -> !outro.getId().equals(idAtual))
                    .ifPresent(outro -> {
                        throw new RegraNegocioException(
                                "A camisa " + atleta.getNumeroCamisa() + " já é usada por " + outro.getNome() + " nesta equipe.");
                    });
        }
    }
}
