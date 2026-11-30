package br.com.suporteia.ai;

import br.com.suporteia.model.*;
import br.com.suporteia.repository.ArtigoRepository;
import br.com.suporteia.repository.TicketRepository;
import br.com.suporteia.service.Estatisticas;
import br.com.suporteia.service.TicketService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

/**
 * Ferramentas (Tool Calling) que o assistente pode chamar sozinho para consultar
 * e alterar o banco de dados durante a conversa.
 */
@Component
public class SuporteTools {

    public record TicketResumo(Long numero, String titulo, String cliente, String status,
                               String prioridade, String categoria, String sentimento,
                               String resumo, String abertoEm) {
        static TicketResumo de(Ticket t) {
            return new TicketResumo(t.getId(), t.getTitulo(), t.getCliente(),
                    t.getStatus().getDescricao(),
                    t.getPrioridade() == null ? null : t.getPrioridade().getDescricao(),
                    t.getCategoria() == null ? null : t.getCategoria().getDescricao(),
                    t.getSentimento() == null ? null : t.getSentimento().getDescricao(),
                    t.getResumoIa(), String.valueOf(t.getCriadoEm()));
        }
    }

    public record TicketDetalhe(TicketResumo dados, String descricao, String respostaFinal) {
    }

    public record ArtigoResumo(Long id, String titulo, String categoria, String conteudo) {
    }

    private final TicketRepository ticketRepository;
    private final ArtigoRepository artigoRepository;
    private final TicketService ticketService;

    public SuporteTools(TicketRepository ticketRepository, ArtigoRepository artigoRepository, TicketService ticketService) {
        this.ticketRepository = ticketRepository;
        this.artigoRepository = artigoRepository;
        this.ticketService = ticketService;
    }

    @Tool(description = "Busca um ticket pelo número e retorna todos os detalhes, incluindo a descrição completa")
    public Object buscarTicket(@ToolParam(description = "Número (id) do ticket") Long numero) {
        return ticketRepository.findById(numero)
                .<Object>map(t -> new TicketDetalhe(TicketResumo.de(t), t.getDescricao(), t.getRespostaFinal()))
                .orElse("Ticket #" + numero + " não existe.");
    }

    @Tool(description = "Lista tickets, com filtros opcionais. Valores de status: ABERTO, EM_ANDAMENTO, RESOLVIDO, FECHADO. "
            + "Prioridade: BAIXA, MEDIA, ALTA, CRITICA. Categoria: ACESSO_LOGIN, FINANCEIRO, ERRO_SISTEMA, DUVIDA_USO, SUGESTAO, OUTROS.")
    public List<TicketResumo> listarTickets(
            @ToolParam(description = "Filtro de status", required = false) String status,
            @ToolParam(description = "Filtro de prioridade", required = false) String prioridade,
            @ToolParam(description = "Filtro de categoria", required = false) String categoria) {
        return ticketRepository.filtrar(
                        parse(Status.class, status), parse(Prioridade.class, prioridade), parse(Categoria.class, categoria))
                .stream().limit(30).map(TicketResumo::de).toList();
    }

    @Tool(description = "Procura tickets cujo título ou descrição contenham um termo")
    public List<TicketResumo> pesquisarTickets(@ToolParam(description = "Termo a pesquisar") String termo) {
        return ticketRepository.buscarPorTermo(termo).stream().limit(20).map(TicketResumo::de).toList();
    }

    @Tool(description = "Retorna as estatísticas gerais dos tickets: total e contagens por status, prioridade, categoria e sentimento")
    public String estatisticas() {
        Estatisticas e = ticketService.estatisticas();
        return "Total: " + e.total()
                + "\nPor status: " + e.porStatusTexto()
                + "\nPor prioridade: " + e.porPrioridadeTexto()
                + "\nPor categoria: " + e.porCategoriaTexto()
                + "\nPor sentimento: " + e.porSentimentoTexto();
    }

    @Tool(description = "Pesquisa artigos na base de conhecimento por palavra-chave")
    public List<ArtigoResumo> buscarArtigos(@ToolParam(description = "Palavra-chave") String termo) {
        return artigoRepository.buscarPorTermo(termo).stream().limit(5)
                .map(a -> new ArtigoResumo(a.getId(), a.getTitulo(), a.getCategoria().getDescricao(), a.getConteudo()))
                .toList();
    }

    @Tool(description = "Altera o status de um ticket. Use somente quando o usuário pedir explicitamente.")
    public String alterarStatusTicket(
            @ToolParam(description = "Número do ticket") Long numero,
            @ToolParam(description = "Novo status: ABERTO, EM_ANDAMENTO, RESOLVIDO ou FECHADO") String novoStatus) {
        Status status = parse(Status.class, novoStatus);
        if (status == null) return "Status inválido: " + novoStatus;
        if (!ticketRepository.existsById(numero)) return "Ticket #" + numero + " não existe.";
        ticketService.alterarStatus(numero, status);
        return "Ticket #" + numero + " atualizado para " + status.getDescricao() + ".";
    }

    private static <E extends Enum<E>> E parse(Class<E> tipo, String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase(Locale.ROOT).replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
