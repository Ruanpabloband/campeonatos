package br.ufersa.campeonatos.service;

import br.ufersa.campeonatos.dto.LinhaClassificacao;
import br.ufersa.campeonatos.model.Inscricao;
import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.model.SituacaoInscricao;
import br.ufersa.campeonatos.model.SituacaoPartida;
import br.ufersa.campeonatos.repository.InscricaoRepository;
import br.ufersa.campeonatos.repository.PartidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RF07: classificação do campeonato, calculada a partir das partidas finalizadas.
 *
 * RN05 (ordem): pontos, saldo de gols, gols pró (todos do maior para o menor).
 * Por último o nome da equipe, apenas para a exibição ficar estável.
 */
@Service
public class ClassificacaoService {

    static final Comparator<LinhaClassificacao> ORDEM_CLASSIFICACAO =
            Comparator.comparingInt(LinhaClassificacao::getPontos).reversed()
                    .thenComparing(Comparator.comparingInt(LinhaClassificacao::getSaldo).reversed())
                    .thenComparing(Comparator.comparingInt(LinhaClassificacao::getGolsPro).reversed())
                    .thenComparing(linha -> linha.getEquipe().getNome(), String.CASE_INSENSITIVE_ORDER);

    private final InscricaoRepository inscricaoRepository;
    private final PartidaRepository partidaRepository;

    public ClassificacaoService(InscricaoRepository inscricaoRepository, PartidaRepository partidaRepository) {
        this.inscricaoRepository = inscricaoRepository;
        this.partidaRepository = partidaRepository;
    }

    @Transactional(readOnly = true)
    public List<LinhaClassificacao> calcular(Long campeonatoId) {
        // 1. Uma linha para cada equipe aprovada, mesmo sem jogos (chave: id da equipe).
        Map<Long, LinhaClassificacao> linhas = new LinkedHashMap<>();
        for (Inscricao inscricao : inscricaoRepository
                .findByCampeonatoIdAndSituacaoOrderByDataInscricaoAscIdAsc(campeonatoId, SituacaoInscricao.APROVADA)) {
            linhas.put(inscricao.getEquipe().getId(), new LinhaClassificacao(inscricao.getEquipe()));
        }

        // 2. Soma cada partida finalizada nas linhas do mandante e do visitante.
        for (Partida partida : partidaRepository.findByCampeonatoIdOrderByRodadaAscIdAsc(campeonatoId)) {
            if (partida.getSituacao() != SituacaoPartida.FINALIZADA) {
                continue; // partida agendada não conta
            }
            LinhaClassificacao mandante = linhas.get(partida.getMandante().getId());
            LinhaClassificacao visitante = linhas.get(partida.getVisitante().getId());
            if (mandante != null) {
                mandante.registrarPartida(partida.getGolsMandante(), partida.getGolsVisitante());
            }
            if (visitante != null) {
                visitante.registrarPartida(partida.getGolsVisitante(), partida.getGolsMandante());
            }
        }

        // 3. Ordena pelos critérios da RN05.
        List<LinhaClassificacao> classificacao = new ArrayList<>(linhas.values());
        classificacao.sort(ORDEM_CLASSIFICACAO);
        return classificacao;
    }
}
