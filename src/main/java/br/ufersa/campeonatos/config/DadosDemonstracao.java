package br.ufersa.campeonatos.config;

import br.ufersa.campeonatos.model.Atleta;
import br.ufersa.campeonatos.model.Campeonato;
import br.ufersa.campeonatos.model.Equipe;
import br.ufersa.campeonatos.model.Partida;
import br.ufersa.campeonatos.service.AtletaService;
import br.ufersa.campeonatos.service.CampeonatoService;
import br.ufersa.campeonatos.service.EquipeService;
import br.ufersa.campeonatos.service.InscricaoService;
import br.ufersa.campeonatos.service.PartidaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

/**
 * Carrega dados de demonstração ao subir a aplicação, só se o banco
 * não tiver nenhum campeonato. Tudo passa pelos SERVICES e pelas
 * transições das entidades, então todas as regras (RN01 a RN06) são
 * verificadas, exatamente como se fosse feito pelas telas.
 *
 * Estado final:
 * 1. Copa UFERSA de Futsal 2026: em andamento, 4 equipes, 6 partidas
 *    (4 com resultado, 2 agendadas na 3ª rodada).
 * 2. Torneio de Vôlei Interclasses: inscrições abertas, 1 aprovada e 2 pendentes.
 * 3. Copa de Handebol 2027: em planejamento.
 */
@Component
@Profile("!test")
public class DadosDemonstracao implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosDemonstracao.class);

    private final CampeonatoService campeonatoService;
    private final EquipeService equipeService;
    private final AtletaService atletaService;
    private final InscricaoService inscricaoService;
    private final PartidaService partidaService;

    public DadosDemonstracao(CampeonatoService campeonatoService,
                             EquipeService equipeService,
                             AtletaService atletaService,
                             InscricaoService inscricaoService,
                             PartidaService partidaService) {
        this.campeonatoService = campeonatoService;
        this.equipeService = equipeService;
        this.atletaService = atletaService;
        this.inscricaoService = inscricaoService;
        this.partidaService = partidaService;
    }

    @Override
    public void run(String... args) {
        if (!campeonatoService.listar().isEmpty()) {
            return; // banco já tem dados: não mexe em nada
        }

        // ---------- Equipes (5 atletas cada) ----------

        Equipe carcaras = equipe("Carcarás da Computação", "Marcos Vinícius Lima", "Mossoró",
                atleta("Lucas Andrade", "2022010011", 10, "2003-04-12"),
                atleta("Pedro Henrique Costa", "2022010012", 7, "2002-09-30"),
                atleta("João Victor Rocha", "2023010013", 1, "2004-01-18"),
                atleta("Matheus Oliveira", "2023010014", 9, "2003-11-05"),
                atleta("Gabriel Fernandes", "2024010015", 5, "2005-06-22"));

        // Rafael Nogueira (2023010047) joga futsal pelos Leões e vôlei pelos Guerreiros:
        // permitido (equipes diferentes), mas usado para demonstrar a RN03 no vôlei.
        Equipe leoes = equipe("Leões da Engenharia Civil", "Ana Beatriz Duarte", "Mossoró",
                atleta("Rafael Nogueira", "2023010047", 8, "2003-03-14"),
                atleta("Thiago Medeiros", "2022020021", 10, "2002-07-08"),
                atleta("Felipe Cavalcante", "2022020022", 1, "2002-12-19"),
                atleta("Vinícius Araújo", "2023020023", 4, "2004-02-27"),
                atleta("Caio Bezerra", "2024020024", 11, "2005-08-03"));

        Equipe falcoes = equipe("Falcões da Agronomia", "José Wellington Melo", "Mossoró",
                atleta("Arthur Freitas", "2022030031", 9, "2002-05-21"),
                atleta("Davi Moura", "2023030032", 1, "2003-10-10"),
                atleta("Samuel Teixeira", "2023030033", 6, "2004-03-15"),
                atleta("Enzo Barbosa", "2024030034", 10, "2005-01-29"),
                atleta("Heitor Pinheiro", "2024030035", 3, "2005-09-17"));

        Equipe tubaroes = equipe("Tubarões do Direito", "Carla Regina Souto", "Mossoró",
                atleta("Bruno Carvalho", "2022040041", 10, "2001-11-02"),
                atleta("Igor Maia", "2022040042", 1, "2002-04-25"),
                atleta("Leonardo Dantas", "2023040043", 7, "2003-07-13"),
                atleta("Daniel Fontes", "2023040044", 2, "2004-06-06"),
                atleta("Gustavo Queiroz", "2024040045", 9, "2005-02-11"));

        Equipe sertanejos = equipe("Sertanejos de Angicos", "Francisco Alves Neto", "Angicos",
                atleta("Maria Eduarda Silva", "2022050051", 10, "2002-08-09"),
                atleta("Ana Clara Batista", "2023050052", 7, "2003-12-01"),
                atleta("Júlia Fernandes", "2023050053", 4, "2004-05-19"),
                atleta("Beatriz Rocha", "2024050054", 12, "2005-03-23"),
                atleta("Larissa Monteiro", "2024050055", 1, "2005-10-30"));

        Equipe guerreiros = equipe("Guerreiros de Caraúbas", "Patrícia Gurgel", "Caraúbas",
                atleta("Rafael Nogueira", "2023010047", 8, "2003-03-14"),
                atleta("Antônio Neto", "2022060061", 10, "2002-01-16"),
                atleta("Diego Rebouças", "2023060062", 5, "2003-06-28"),
                atleta("Marcelo Fernandes", "2023060063", 1, "2004-09-04"),
                atleta("Kaique Lopes", "2024060064", 3, "2005-04-07"));

        // ---------- 1. Copa UFERSA de Futsal 2026: em andamento ----------

        Campeonato futsal = campeonato("Copa UFERSA de Futsal 2026", "Futsal",
                LocalDate.of(2026, 11, 23), 5, 4);
        campeonatoService.abrirInscricoes(futsal.getId());
        for (Equipe equipe : List.of(carcaras, leoes, falcoes, tubaroes)) {
            Long inscricaoId = inscricaoService.inscrever(futsal.getId(), equipe.getId()).getId();
            inscricaoService.aprovar(inscricaoId);
        }
        campeonatoService.iniciar(futsal.getId()); // RN04 + geração da tabela (6 partidas)

        // Rodadas 1 e 2. Resultado: Carcarás e Leões com 4 pontos (saldo +3 x +1);
        // Falcões e Tubarões com 1 ponto (saldo -1 x -3). Empates decididos pelo saldo.
        // A rodada 3 (Carcarás x Leões e Falcões x Tubarões) fica para a apresentação.
        resultado(futsal, carcaras, 4, 1, tubaroes);
        resultado(futsal, leoes, 1, 0, falcoes);
        resultado(futsal, falcoes, 2, 2, carcaras);
        resultado(futsal, leoes, 1, 1, tubaroes);

        // ---------- 2. Torneio de Vôlei Interclasses: inscrições abertas ----------

        Campeonato volei = campeonato("Torneio de Vôlei Interclasses", "Vôlei",
                LocalDate.of(2026, 12, 14), 5, 3);
        campeonatoService.abrirInscricoes(volei.getId());
        Long inscricaoSertanejos = inscricaoService.inscrever(volei.getId(), sertanejos.getId()).getId();
        inscricaoService.aprovar(inscricaoSertanejos);
        inscricaoService.inscrever(volei.getId(), guerreiros.getId()); // pendente
        inscricaoService.inscrever(volei.getId(), tubaroes.getId());   // pendente
        // Leões NÃO inscrita: tem Rafael Nogueira, que já está nos Guerreiros (RN03).

        // ---------- 3. Copa de Handebol 2027: em planejamento ----------

        // Mínimo de 7 atletas: as equipes de demonstração têm 5 (útil para mostrar a RN02).
        campeonato("Copa de Handebol 2027", "Handebol", LocalDate.of(2027, 3, 8), 7, 4);

        log.info("Dados de demonstração carregados: 3 campeonatos e 6 equipes.");
    }

    // ---------- auxiliares ----------

    private Campeonato campeonato(String nome, String modalidade, LocalDate inicio,
                                  int minAtletasPorEquipe, int minEquipes) {
        Campeonato campeonato = new Campeonato();
        campeonato.setNome(nome);
        campeonato.setModalidade(modalidade);
        campeonato.setDataInicio(inicio);
        campeonato.setMinAtletasPorEquipe(minAtletasPorEquipe);
        campeonato.setMinEquipes(minEquipes);
        return campeonatoService.cadastrar(campeonato);
    }

    private Equipe equipe(String nome, String tecnico, String cidade, Atleta... atletas) {
        Equipe equipe = new Equipe();
        equipe.setNome(nome);
        equipe.setNomeTecnico(tecnico);
        equipe.setCidade(cidade);
        Equipe salva = equipeService.cadastrar(equipe);
        for (Atleta atleta : atletas) {
            atletaService.adicionar(salva.getId(), atleta);
        }
        return salva;
    }

    private Atleta atleta(String nome, String documento, int camisa, String nascimento) {
        Atleta atleta = new Atleta();
        atleta.setNome(nome);
        atleta.setDocumento(documento);
        atleta.setNumeroCamisa(camisa);
        atleta.setDataNascimento(LocalDate.parse(nascimento));
        return atleta;
    }

    /**
     * Registra o placar "equipeA golsA x golsB equipeB" na partida entre as duas,
     * seja qual for o mando de campo que a geração da tabela definiu.
     */
    private void resultado(Campeonato campeonato, Equipe equipeA, int golsA, int golsB, Equipe equipeB) {
        Collection<List<Partida>> rodadas = partidaService.listarPorRodada(campeonato.getId()).values();
        Partida partida = rodadas.stream()
                .flatMap(List::stream)
                .filter(p -> envolve(p, equipeA) && envolve(p, equipeB))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Partida não encontrada: " + equipeA.getNome() + " x " + equipeB.getNome()));

        boolean aEhMandante = partida.getMandante().getId().equals(equipeA.getId());
        partidaService.registrarResultado(partida.getId(),
                aEhMandante ? golsA : golsB,
                aEhMandante ? golsB : golsA);
    }

    private boolean envolve(Partida partida, Equipe equipe) {
        return partida.getMandante().getId().equals(equipe.getId())
                || partida.getVisitante().getId().equals(equipe.getId());
    }
}
