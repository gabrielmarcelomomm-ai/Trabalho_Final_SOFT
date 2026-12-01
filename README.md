# Rede de hemocentros (SOFT 2026/2)

Domínio do sistema de gestão de uma rede de hemocentros: triagem do doador, doação,
exames sorológicos, fracionamento em bolsas, ciclo de vida da bolsa e estoque.
Java 17 + JUnit 5 (Maven). Padrões: Strategy (`RegraCompatibilidade`),
Observer (`Estoque` → `EstoqueObserver`) e Factory Method (`FabricaHemocomponente`).

## Como rodar os testes

Precisa do **JDK 17** e do **Maven**.

```bash
mvn test
```

O relatório de cobertura fica em `target/site/jacoco/index.html` (JaCoCo).
Na IDE (IntelliJ, VS Code, Eclipse), basta abrir a pasta como projeto Maven e rodar os testes.

## Estrutura

```
src/main/java/br/udesc/hemocentro/dominio/
    Doador, Triagem, Pessoa, Profissional, Regra*, enums e records
    fracionamento/   Doacao + fábricas (Factory Method)
    bolsa/           Bolsa (ciclo de vida)
    estoque/         Estoque + observers (Observer)
src/test/java/br/udesc/hemocentro/dominio/
    DoadorTest, TriagemTest, RegraCompatibilidadeTest (B)
    fracionamento/DoacaoTest, bolsa/BolsaTest, estoque/EstoqueTest (C)
```

Regra do projeto: nenhum método usa `LocalDate.now()`; a data de referência sempre
entra como parâmetro, para os testes darem o mesmo resultado em qualquer dia.
