# Padrão Builder — Receita médica

Exemplo do padrão criacional **Builder**: uma receita tem vários campos opcionais e uma lista de medicamentos. `PrescricaoBuilder` monta o objeto passo a passo (interface fluente) e só entrega a `Prescricao` em `build()`, depois de validar as regras (paciente, médico, formato do CRM, ao menos um medicamento, validade).

## Diagrama UML

![Diagrama UML](docs/diagrama-uml.png)

## Participantes do padrão

| Papel | Classe |
|---|---|
| Builder | `PrescricaoBuilder` |
| Product | `Prescricao` (imutável, construtor package-private) |
| Parte do produto | `Medicamento` |
| Cliente | `Main` |

## Casos de teste (JUnit 5)

`PrescricaoBuilderTest` (13 testes): construção mínima e completa, validade padrão, texto emitido, controle especial, validações (paciente, médico, CRM, medicamento, validade), limite de 30 dias no controle especial, imutabilidade e reuso do builder.

## Como executar

- **IntelliJ**: `File > Open` e selecione a pasta do projeto (o `pom.xml` é importado automaticamente; JDK 11).
  - Testes: botão direito em `src/test/java` > *Run 'All Tests'*.
  - Demonstração: execute a classe `padroescriacionais.builder.Main`.
- **Maven**: `mvn test`

O diagrama pode ser regerado com `python docs/gerar_uml.py` (requer matplotlib).
