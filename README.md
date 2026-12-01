# Sistema de gestão de uma rede de hemocentros

Projeto final de Engenharia de Software (UDESC CCT, 2026/2).
Equipe: Gabriel Marcelo, João Pedro Hanisch e Theo Katzer.

O sistema controla o ciclo do sangue numa rede de hemocentros: triagem do doador,
doação, exames sorológicos, fracionamento em bolsas, ciclo de vida da bolsa,
envio com verificação de compatibilidade e estoque com alerta de nível crítico.

## Onde está cada parte do trabalho

| Item do enunciado | Onde encontrar |
|---|---|
| 1. Descrição do problema, escopo e stakeholders | [`docs/documento-final.pdf`](docs/documento-final.pdf), seção 1 |
| 2. Requisitos (RF, RNF e histórias de usuário) | [`docs/documento-final.pdf`](docs/documento-final.pdf), seção 2 |
| 3. Estimativa de duração (pontos de função + COCOMO) | [`docs/documento-final.pdf`](docs/documento-final.pdf), seção 3 |
| 4. Diagrama de classes UML com padrões de projeto | [`docs/diagrama-de-classes.pdf`](docs/diagrama-de-classes.pdf) (vetorial) e seção 4 do documento |
| 5. Código e testes unitários | [`src/main/java`](src/main/java) e [`src/test/java`](src/test/java) |
| 5. Criticidade dos métodos testados | [`docs/criticidade-dos-metodos.pdf`](docs/criticidade-dos-metodos.pdf) e seção 5 do documento |
| 5. Cobertura dos testes | [`docs/cobertura-jacoco.png`](docs/cobertura-jacoco.png) |
| 6. Vídeo de demonstração dos testes | link na seção 6 do documento |

## Como rodar os testes

Precisa do **JDK 17** e do **Maven**.

```bash
mvn test
```

São 35 testes em 6 classes. O relatório de cobertura (JaCoCo) fica em
`target/site/jacoco/index.html`. Em uma IDE (IntelliJ, VS Code, Eclipse), basta
abrir a pasta como projeto Maven e rodar os testes.

## Estrutura do código

```
src/main/java/br/udesc/hemocentro/dominio/
    Doador, Triagem, Pessoa, Profissional    pessoas e triagem
    RegraCompatibilidade, RegraHemacias,     compatibilidade sanguínea (Strategy)
      RegraPlasma
    Componente, SituacaoBolsa, ...           enums e records
    fracionamento/   Doacao e fábricas de bolsas (Factory Method)
    bolsa/           Bolsa e o seu ciclo de vida
    estoque/         Estoque e observadores de nível crítico (Observer)
src/test/java/br/udesc/hemocentro/dominio/
    DoadorTest, TriagemTest, RegraCompatibilidadeTest
    fracionamento/DoacaoTest, bolsa/BolsaTest, estoque/EstoqueTest
docs/                documento final, diagrama, criticidade e cobertura
```

Nenhum método usa `LocalDate.now()`: a data de referência sempre entra como
parâmetro, para os testes darem o mesmo resultado em qualquer dia.
