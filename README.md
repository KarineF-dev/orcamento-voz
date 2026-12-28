# Orçamento por voz com Spring AI

API de controle de gastos que aceita comandos de voz. O áudio é transcrito, a IA escolhe qual função da aplicação executar e a resposta volta em texto.

Projeto do desafio da DIO, baseado no [05-spring-ai](https://github.com/digitalinnovationone/dio-spring-boot-learning-track/tree/main/05-spring-ai).

## Funcionalidades

- Registrar e consultar gastos por categoria.
- Ver o total gasto, geral e por categoria.
- Agendar contas mensais ou pagamentos únicos.
- Enviar comandos por áudio.

## O que mudei no projeto base

- Troquei a OpenAI pelo Google Gemini.
- Adicionei o resumo de gastos, o agendamento e a categoria `BILLS`.
- A resposta da IA agora é em texto, junto com o comando entendido.
- Incluí validações antes de salvar.
- Corrigi a exibição de valores em centavos como reais.
- Troquei o MySQL pelo H2, que não precisa de Docker.

## Tecnologias

Java 25, Spring Boot 4, Spring AI, Google Gemini, Spring Data JPA, H2 e Gradle.

## Como rodar


Você precisa do JDK 25 e de uma chave do [Google AI Studio](https://aistudio.google.com/app/apikey).

No PowerShell, dentro da pasta do projeto:

```powershell
$env:GEMINI_API_KEY=" sua-chave "
.\gradlew.bat bootRun
```

Quando aparecer `Started BudgetingApplication`, a API está em `http://localhost:8080`.

Para rodar os testes:

```powershell
.\gradlew.bat test --tests "dio.budgeting.*RulesTest"
```

## Endpoints

| Método | Caminho | O que faz |
|---|---|---|
| POST | `/transactions` | Registra um gasto |
| GET | `/transactions/{categoria}` | Lista por categoria |
| GET | `/transactions/summary` | Mostra os totais |
| GET | `/transactions/scheduled` | Lista os próximos pagamentos |
| POST | `/transactions/ai` | Recebe um comando em áudio |

Categorias: `GROCERIES`, `PHARMA`, `AUTO` e `BILLS`.

## Exemplos

Os valores são enviados em centavos (`1050` = R$ 10,50).

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/transactions -ContentType "application/json" -Body '{"description":"Mercado","category":"GROCERIES","amount":1050}'

Invoke-RestMethod http://localhost:8080/transactions/summary

curl.exe -X POST http://localhost:8080/transactions/ai -F "file=@pergunta.mp3"
```

## Situação dos testes

O registro de gasto e o resumo foram testados com a aplicação rodando. O fluxo por áudio foi implementado, mas ainda não testado.

## O que aprendi neste projeto 

- Como organizar uma API em domínio, casos de uso e infraestrutura
- Como o Tool Calling permite que a IA execute funções da aplicação
- A trocar o banco de dados e configurar a chave por variável de ambiente
- A ler o log para identificar problemas, como o banco já em uso por outro processo