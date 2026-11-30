package br.com.suporteia.ai;

import br.com.suporteia.model.Artigo;
import br.com.suporteia.model.Ticket;
import br.com.suporteia.service.Estatisticas;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Concentra as funcionalidades de GenAI ligadas aos tickets:
 * triagem (saída estruturada), sugestão de resposta (RAG com a base de conhecimento),
 * geração de artigos e relatório executivo.
 */
@Service
public class SuporteIaService {

    private static final Logger log = LoggerFactory.getLogger(SuporteIaService.class);

    private static final String SISTEMA_TRIAGEM = """
            Você é um analista de suporte sênior do GestorPro, um sistema de gestão (ERP) vendido como SaaS.
            Sua tarefa é fazer a triagem de chamados: classificar categoria, prioridade e sentimento,
            escrever um resumo curto e sugerir palavras-chave. Seja criterioso com a prioridade:
            reclamações irritadas não são automaticamente críticas; o que define a prioridade é o impacto.
            """;

    private static final String SISTEMA_RESPOSTA = """
            Você é um atendente de suporte do GestorPro. Escreva respostas em português do Brasil,
            cordiais, claras e objetivas, tratando o cliente pelo primeiro nome.
            Regras:
            - Baseie-se SOMENTE nos artigos da base de conhecimento fornecidos.
            - Se os artigos não cobrirem o problema, não invente procedimentos: agradeça, diga que o caso
              foi encaminhado à equipe técnica e peça as informações que faltam para investigar.
            - Se o cliente estiver irritado, reconheça o incômodo com empatia, sem exageros.
            - Use passos numerados quando houver procedimento. Termine com uma assinatura "Equipe de Suporte GestorPro".
            - Não use Markdown pesado; o texto será enviado por e-mail.
            """;

    private static final String SISTEMA_ARTIGO = """
            Você escreve a base de conhecimento do GestorPro. Transforme chamados resolvidos em artigos
            reutilizáveis, genéricos (sem nomes, e-mails ou dados do cliente), em português do Brasil.
            """;

    private static final String SISTEMA_RELATORIO = """
            Você é um coordenador de suporte. Escreva um relatório executivo curto em Markdown, em português,
            com as seções: "Visão geral", "Pontos de atenção" e "Recomendações" (3 a 5 itens acionáveis).
            Use os números fornecidos; não invente dados.
            """;

    private final ChatClient chatClient;

    public SuporteIaService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    /** Classifica o ticket usando saída estruturada (record TriagemIA). */
    public TriagemIA triar(Ticket ticket) {
        return executar("triagem", () -> chatClient.prompt()
                .system(SISTEMA_TRIAGEM)
                .user(u -> u.text("""
                                Título do chamado: {titulo}
                                Descrição do cliente:
                                {descricao}
                                """)
                        .param("titulo", ticket.getTitulo())
                        .param("descricao", ticket.getDescricao()))
                .call()
                .entity(TriagemIA.class));
    }

    /** Redige uma resposta ao cliente usando artigos da base de conhecimento como contexto. */
    public String sugerirResposta(Ticket ticket, List<Artigo> artigosRelevantes) {
        String contexto = artigosRelevantes.isEmpty()
                ? "(nenhum artigo relevante encontrado)"
                : artigosRelevantes.stream()
                    .map(a -> "### " + a.getTitulo() + "\n" + a.getConteudo())
                    .collect(Collectors.joining("\n\n"));

        return executar("sugestão de resposta", () -> chatClient.prompt()
                .system(SISTEMA_RESPOSTA)
                .user(u -> u.text("""
                                ARTIGOS DA BASE DE CONHECIMENTO:
                                {contexto}

                                CHAMADO #{id}
                                Cliente: {cliente}
                                Título: {titulo}
                                Descrição: {descricao}

                                Escreva a resposta ao cliente.
                                """)
                        .param("contexto", contexto)
                        .param("id", String.valueOf(ticket.getId()))
                        .param("cliente", ticket.getCliente())
                        .param("titulo", ticket.getTitulo())
                        .param("descricao", ticket.getDescricao()))
                .call()
                .content());
    }

    /** Gera um artigo da base de conhecimento a partir de um ticket resolvido. */
    public ArtigoGerado gerarArtigo(Ticket ticket) {
        return executar("geração de artigo", () -> chatClient.prompt()
                .system(SISTEMA_ARTIGO)
                .user(u -> u.text("""
                                Problema relatado: {titulo}
                                {descricao}

                                Solução aplicada pela equipe:
                                {solucao}
                                """)
                        .param("titulo", ticket.getTitulo())
                        .param("descricao", ticket.getDescricao())
                        .param("solucao", ticket.getRespostaFinal() == null ? "" : ticket.getRespostaFinal()))
                .call()
                .entity(ArtigoGerado.class));
    }

    /** Analisa as estatísticas e os tickets em aberto e produz um relatório executivo. */
    public String relatorioExecutivo(Estatisticas est, List<Ticket> emAberto) {
        String lista = emAberto.stream()
                .map(t -> "- #%d [%s | %s | %s] %s".formatted(
                        t.getId(),
                        t.getPrioridade() == null ? "?" : t.getPrioridade().getDescricao(),
                        t.getCategoria() == null ? "?" : t.getCategoria().getDescricao(),
                        t.getSentimento() == null ? "?" : t.getSentimento().getDescricao(),
                        t.getResumoIa() != null ? t.getResumoIa() : t.getTitulo()))
                .collect(Collectors.joining("\n"));

        return executar("relatório", () -> chatClient.prompt()
                .system(SISTEMA_RELATORIO)
                .user(u -> u.text("""
                                Total de tickets: {total}
                                Por status: {status}
                                Por prioridade: {prioridade}
                                Por categoria: {categoria}
                                Por sentimento: {sentimento}

                                Tickets ainda não resolvidos:
                                {lista}
                                """)
                        .param("total", String.valueOf(est.total()))
                        .param("status", est.porStatusTexto())
                        .param("prioridade", est.porPrioridadeTexto())
                        .param("categoria", est.porCategoriaTexto())
                        .param("sentimento", est.porSentimentoTexto())
                        .param("lista", lista.isEmpty() ? "(nenhum)" : lista))
                .call()
                .content());
    }

    /** Envolve a chamada ao modelo para padronizar o tratamento de erros. */
    private <T> T executar(String operacao, Supplier<T> chamada) {
        try {
            T resultado = chamada.get();
            if (resultado == null) {
                throw new IllegalStateException("O modelo retornou uma resposta vazia");
            }
            return resultado;
        } catch (Exception e) {
            log.warn("Falha na IA ({}): {}", operacao, e.getMessage());
            throw new IaIndisponivelException(
                    "Não foi possível concluir a " + operacao + " com a IA. "
                            + "Verifique a chave/URL do provedor (OPENAI_API_KEY) e tente novamente.", e);
        }
    }
}
