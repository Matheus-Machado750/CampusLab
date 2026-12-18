# CampusLab - TP2 | Desenvolvimento Back-End

Projeto standalone em Java 21 para o TP2. Implementa o modelo orientado a objetos do CampusLab, com herança, polimorfismo, encapsulamento, coleções e tratamento de exceções.

## Requisitos

- JDK 21 instalado.
- IntelliJ IDEA ou terminal com `javac` e `java` disponíveis no PATH.

## Dados demonstrativos

A aplicação inicia com três equipamentos cadastrados e três usuários de demonstração:

- Aluna: Ana Souza (`A100`)
- Professor: Carlos Lima (`P200`)
- Responsável: Julia Costa (`R900`)

Os dados ficam apenas em memória e são recriados ao iniciar o programa.

## Fluxo rápido para demonstrar no vídeo

1. Opção `1`: consultar o inventário.
2. Opção `2`: solicitar empréstimo; escolha aluno e `PAT-001`.
3. Opção `6`: o responsável aprova a solicitação.
4. Opção `7`: confirmar retirada.
5. Opção `8`: registrar devolução.
6. Opção `5`: mostrar o histórico geral com o empréstimo finalizado.

Também é possível demonstrar o cadastro de patrimônio duplicado (opção 4), o cancelamento (opção 9) e a manutenção (opções 10 e 11).

## Documentação

- `docs/diagrama_classes/`: fonte PlantUML do diagrama de classes.
- `docs/diagramas_sequencia/`: três diagramas de sequência.
- `docs/diagramas_comunicacao/`: três diagramas de comunicação equivalentes.
- `docs/rastreabilidade/`: relatório de rastreabilidade modelo-código e decisões de análise.
