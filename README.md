# Sistema de Organização de Campeonatos Esportivos

Projeto final de Análise e Projeto de Sistemas Orientados a Objetos (UFERSA).

## Tecnologias
Java 21 · Spring Boot (Web, Data JPA, Validation) · Thymeleaf · H2 / PostgreSQL · Maven

## Como executar
1. Instale o JDK 21.
2. Na raiz do projeto: `./mvnw spring-boot:run`
3. Acesse http://localhost:8080
4. Console do banco H2: http://localhost:8080/h2-console
   (JDBC URL: `jdbc:h2:mem:campeonatos`, usuário `sa`, sem senha)

Para usar PostgreSQL: `./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres`

Testes unitários (estados do campeonato, inscrição RN01–RN03, geração da tabela e classificação): `./mvnw test`

## Dados de demonstração
Com o banco vazio, a aplicação cadastra automaticamente (classe `DadosDemonstracao`,
usando os services, ou seja, respeitando todas as regras):
- 6 equipes com 5 atletas cada;
- **Copa UFERSA de Futsal 2026**: em andamento, 4 equipes, 2 rodadas jogadas e a 3ª agendada;
- **Torneio de Vôlei Interclasses**: inscrições abertas (1 aprovada, 2 pendentes);
- **Copa de Handebol 2027**: em planejamento (mínimo de 7 atletas por equipe).

Como o H2 é em memória, os dados voltam ao estado inicial sempre que a aplicação é reiniciada.

## Estrutura
```
br.ufersa.campeonatos
├── controller   (telas e rotas)
├── service      (regras de negócio)
├── repository   (acesso a dados)
├── model        (entidades e enums)
├── dto          (LinhaClassificacao: linha da tabela de classificação)
├── exception    (RegraNegocioException)
└── config       (DadosDemonstracao: dados carregados ao iniciar)
```
## Diagramas UML
Feitos no Astah e exportados em PNG para `/docs`:

| Figura | Diagrama |
|---|---|
| 3.1 | [Casos de uso](docs/3.1-casos-de-uso.png) |
| 3.4 | [Classes de análise](docs/3.4-classes-analise.png) |
| 4.1A | [Classes de projeto: domínio](docs/4.1A-classes-projeto-dominio.png) |
| 4.1B | [Classes de projeto: camadas](docs/4.1B-classes-projeto-camadas.png) |
| 4.2 | [Sequência: registrar resultado (RF06)](docs/4.2-sequencia-registrar-resultado.png) |
| 4.3 | [Atividades: das inscrições ao início do campeonato](docs/4.3-atividades-inscricoes.png) |
| 4.4 | [Estados do campeonato](docs/4.4-estados-campeonato.png) |
