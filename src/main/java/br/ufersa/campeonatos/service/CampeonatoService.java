package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.exception.RegraNegocioException;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.repository.CampeonatoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * RF01: cadastrar, consultar, editar e excluir campeonato,
 * incluindo a alteração da situação (abrir inscrições e cancelar).
 * "Iniciar" e "encerrar" entram na Parte 5 (RN04 e RN06).
 */
@Service
public class CampeonatoService {

    private final CampeonatoRepository repository;

    public CampeonatoService(CampeonatoRepository repository) {
        this.repository = repository;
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

    @Transactional
    public void cancelar(Long id) {
        buscarPorId(id).cancelar();
    }
}
