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

## Estrutura
```
br.ufersa.campeonatos
├── controller   (telas e rotas)
├── service      (regras de negócio)
├── repository   (acesso a dados)
├── model        (entidades e enums)
└── exception    (RegraNegocioException)
```
Diagramas UML (Astah, exportados em PNG) ficam em `/docs`.
