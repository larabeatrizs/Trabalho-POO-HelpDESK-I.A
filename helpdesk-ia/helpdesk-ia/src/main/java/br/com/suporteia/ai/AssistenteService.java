package br.com.suporteia.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Assistente conversacional para a equipe de suporte.
 * Usa memória de conversa (MessageChatMemoryAdvisor) e Tool Calling (SuporteTools)
 * para responder perguntas consultando o banco de dados em tempo real.
 */
@Service
public class AssistenteService {

    private static final Logger log = LoggerFactory.getLogger(AssistenteService.class);

    private static final String SISTEMA = """
            Você é o "Copiloto", assistente interno da equipe de suporte do GestorPro.
            Você ajuda atendentes a entender a fila de chamados, encontrar tickets, consultar
            a base de conhecimento, redigir respostas e priorizar o trabalho.
            Regras:
            - Responda sempre em português do Brasil, de forma objetiva. Use Markdown (listas, negrito, tabelas curtas).
            - Para qualquer informação sobre tickets ou números, USE AS FERRAMENTAS; nunca invente dados.
            - Ao citar tickets, mostre o número no formato #123.
            - Só altere status de ticket quando o usuário pedir explicitamente, e confirme o que foi feito.
            - Data de hoje: %s.
            """;

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    public AssistenteService(ChatClient.Builder builder, ChatMemory chatMemory, SuporteTools tools) {
        this.chatMemory = chatMemory;
        this.chatClient = builder
                .defaultSystem(SISTEMA.formatted(LocalDate.now()))
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(tools)
                .build();
    }

    public String conversar(String conversaId, String mensagem) {
        try {
            return chatClient.prompt()
                    .user(mensagem)
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversaId))
                    .call()
                    .content();
        } catch (Exception e) {
            log.warn("Falha no assistente: {}", e.getMessage());
            throw new IaIndisponivelException(
                    "O assistente não conseguiu responder agora. Verifique a configuração da IA (OPENAI_API_KEY).", e);
        }
    }

    public void limparConversa(String conversaId) {
        chatMemory.clear(conversaId);
    }
}
