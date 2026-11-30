# HelpDesk IA — Central de suporte com Spring AI

Sistema web de **atendimento ao cliente (help desk)** de uma empresa fictícia de software (o ERP *GestorPro*).
Clientes abrem chamados (tickets) e a **IA generativa, integrada via Spring AI**, ajuda a equipe de suporte em todas as etapas.

| Requisito | Como foi atendido |
|---|---|
| Integração com banco de dados | Spring Data JPA + **H2** (padrão, em arquivo) ou **PostgreSQL** (perfil `postgres`). Tabelas `tickets` e `artigos`. |
| Interface web | Spring MVC + **Thymeleaf** + Bootstrap 5: dashboard, tickets, base de conhecimento e chat. |
| Integração com GenAI via Spring AI | `spring-ai-starter-model-openai` com a API `ChatClient` (OpenAI ou qualquer provedor compatível: Ollama, Groq...). |
| Funcionalidades com GenAI | 5 funcionalidades, descritas abaixo. |

## Funcionalidades de IA

| # | Funcionalidade | Recurso do Spring AI usado | Onde fica no código |
|---|---|---|---|
| 1 | **Triagem automática**: ao abrir um ticket, a IA define categoria, prioridade, sentimento do cliente, resumo e tags | *Structured Output*: `.call().entity(TriagemIA.class)` converte a resposta para um `record` Java | `SuporteIaService.triar()` |
| 2 | **Sugestão de resposta** ao cliente com base nos artigos da empresa | *RAG* simples: busca artigos relevantes no banco e os injeta no prompt; *Prompt templates* com parâmetros | `SuporteIaService.sugerirResposta()` e `TicketService.artigosRelevantes()` |
| 3 | **Ticket → artigo**: transforma um ticket resolvido em artigo para a base de conhecimento | *Structured Output* (`ArtigoGerado`) | `SuporteIaService.gerarArtigo()` |
| 4 | **Relatório executivo** do dashboard, com pontos de atenção e recomendações | Prompt com dados agregados do banco | `SuporteIaService.relatorioExecutivo()` |
| 5 | **Copiloto (chat)**: assistente que conversa sobre a fila e **consulta/altera o banco sozinho** | *Chat Memory* (`MessageChatMemoryAdvisor`) + *Tool Calling* (`@Tool`) | `AssistenteService` e `SuporteTools` |

Exemplos de perguntas para o Copiloto:
- "Quais tickets críticos estão em aberto?"
- "Resuma o ticket #3 e sugira uma resposta"
- "Existe artigo sobre boleto?"
- "Marque o ticket #4 como resolvido"

## Arquitetura

```
src/main/java/br/com/suporteia
├── model/         Entidades JPA (Ticket, Artigo) e enums (Status, Prioridade, Categoria, Sentimento)
├── repository/    Repositórios Spring Data JPA
├── ai/            Integração com GenAI: SuporteIaService, AssistenteService, SuporteTools, records de saída
├── service/       Regras de negócio (TicketService, Estatisticas)
├── web/           Controllers MVC e endpoint REST do chat
└── config/        Memória do chat (IaConfig) e dados iniciais (DadosIniciais)
src/main/resources
├── templates/     Páginas Thymeleaf
├── static/        CSS e JavaScript (chat via fetch)
└── application.yml
```

Fluxo da triagem:
```
Formulário → TicketController → TicketService.abrir()
                                   ├─ SuporteIaService.triar() → ChatClient → LLM → TriagemIA (JSON → record)
                                   └─ TicketRepository.save() → banco
```
Se a IA falhar (sem chave, sem internet), o ticket **é salvo mesmo assim** com valores padrão e o usuário vê um aviso.

## Como executar

**Requisito:** apenas Java 17+. Não precisa instalar o Maven: o projeto traz o Maven Wrapper (`mvnw`), que baixa o Maven sozinho na primeira execução.

### 1. Configurar a IA

Com OpenAI:
```bash
export OPENAI_API_KEY=sk-...          # Windows PowerShell: $env:OPENAI_API_KEY="sk-..."
```

Alternativa gratuita e local com **Ollama** (API compatível com a da OpenAI):
```bash
ollama pull llama3.1
export OPENAI_BASE_URL=http://localhost:11434
export OPENAI_API_KEY=ollama
export OPENAI_MODEL=llama3.1
```

Também funciona com Groq (`OPENAI_BASE_URL=https://api.groq.com/openai`) e outros provedores compatíveis.

### 2. Rodar

Windows (terminal do VS Code / PowerShell):
```powershell
.\mvnw.cmd spring-boot:run
```
Mac/Linux:
```bash
./mvnw spring-boot:run
```
Acesse **http://localhost:8080**. Na primeira execução o banco é populado com 8 artigos e 5 tickets de exemplo.

Console do H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/helpdesk`, usuário `sa`, sem senha).

### 3. (Opcional) Usar PostgreSQL

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Testes

```bash
./mvnw test      # Windows: .\mvnw.cmd test
```
Os testes de `TicketServiceTest` simulam a IA com Mockito, inclusive o cenário de falha do provedor.

## Roteiro de demonstração

1. **Dashboard**: veja os indicadores e clique em *Gerar relatório executivo com IA*.
2. **Novo ticket**: abra um chamado, por exemplo "Desde a atualização o relatório de vendas não carrega e preciso apresentar hoje para a diretoria". A IA classifica sozinha.
3. No ticket, clique em *Gerar resposta com IA*: a resposta usa os artigos da base. Edite, marque como **Resolvido** e registre.
4. Clique em *Transformar em artigo com IA*: o novo artigo aparece na base de conhecimento.
5. **Copiloto**: pergunte "quais tickets estão com cliente muito insatisfeito?" ou peça "feche o ticket #5".

## Tecnologias

Java 17 · Spring Boot 3.4 · Spring AI 1.0 · Spring Data JPA / Hibernate · H2 / PostgreSQL · Thymeleaf · Bootstrap 5 · marked.js + DOMPurify (Markdown seguro no navegador)
