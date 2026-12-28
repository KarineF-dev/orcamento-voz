# Orçamento por voz com Spring AI

API que recebe um áudio, transcreve, usa IA para escolher uma função da aplicação (registrar ou consultar gastos) e responde em texto.

Baseado no [projeto 05-spring-ai da DIO](https://github.com/digitalinnovationone/dio-spring-boot-learning-track/tree/main/05-spring-ai).

## Melhorias implementadas

- **Google Gemini:** substitui a OpenAI no chat e na transcrição.
- **Agendamento:** contas mensais (água, luz, internet) e pagamentos únicos por voz, com listagem em `GET /transactions/scheduled`.
- **Resposta em texto:** o endpoint devolve o comando entendido e a resposta.
- **Resumo de gastos:** total geral e por categoria, por voz (nova ferramenta de Tool Calling) ou em `GET /transactions/summary`.
- **Validação:** descrição, valor positivo e categoria são exigidos antes de salvar.
- **Correção:** valores guardados em centavos agora são devolvidos em reais.
- **Testes:** `ExpenseRulesTest`, que roda sem chave de API.

## Tecnologias

Java 25, Spring Boot 4, Spring AI (Google Gemini), Spring Data JPA, MySQL, Docker Compose e Gradle.

## Como executar

Requer JDK 25, Docker e uma chave do [Google AI Studio](https://aistudio.google.com/app/apikey).

```bash
export GEMINI_API_KEY=sua-chave   # PowerShell: $env:GEMINI_API_KEY="sua-chave"
./gradlew test --tests "dio.budgeting.*RulesTest"
./gradlew bootRun
```

## Como testar o fluxo principal

```bash
curl -X POST http://localhost:8080/transactions -H "Content-Type: application/json" \
  -d '{"description":"Mercado","category":"GROCERIES","amount":1050}'

curl http://localhost:8080/transactions/summary

curl -X POST http://localhost:8080/transactions/ai -F "file=@pergunta.mp3"
```

Grave em `pergunta.mp3` algo como "todo dia 10 pago 100 reais de internet, começando no mês que vem" ou "quanto eu gastei no total?". Categorias: `GROCERIES`, `PHARMA` e `AUTO` e `BILLS` (contas da casa).

## O que aprendi

<!-- Escreva aqui, com suas palavras, depois de testar. -->
