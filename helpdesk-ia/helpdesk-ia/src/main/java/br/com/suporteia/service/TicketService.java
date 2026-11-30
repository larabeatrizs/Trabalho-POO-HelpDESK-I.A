package br.com.suporteia.service;

import br.com.suporteia.ai.ArtigoGerado;
import br.com.suporteia.ai.IaIndisponivelException;
import br.com.suporteia.ai.SuporteIaService;
import br.com.suporteia.ai.TriagemIA;
import br.com.suporteia.model.*;
import br.com.suporteia.repository.ArtigoRepository;
import br.com.suporteia.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    /** Palavras ignoradas na busca de artigos relevantes. */
    private static final Set<String> STOPWORDS = Set.of(
            "para", "com", "sem", "uma", "que", "não", "nao", "por", "mais", "como", "está", "esta",
            "meu", "minha", "dos", "das", "nos", "nas", "isso", "quando", "sistema", "favor", "gestorpro");

    private final TicketRepository ticketRepository;
    private final ArtigoRepository artigoRepository;
    private final SuporteIaService ia;

    public TicketService(TicketRepository ticketRepository, ArtigoRepository artigoRepository, SuporteIaService ia) {
        this.ticketRepository = ticketRepository;
        this.artigoRepository = artigoRepository;
        this.ia = ia;
    }

    public Ticket buscar(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Ticket #" + id + " não encontrado"));
    }

    public List<Ticket> filtrar(Status status, Prioridade prioridade, Categoria categoria) {
        return ticketRepository.filtrar(status, prioridade, categoria);
    }

    /**
     * Abre um novo ticket. A triagem por IA é tentada; se falhar, o ticket é salvo
     * mesmo assim com valores padrão, para que o cliente nunca perca o chamado.
     *
     * @return true se a IA conseguiu fazer a triagem
     */
    @Transactional
    public boolean abrir(Ticket ticket) {
        // garante que campos internos não venham do formulário
        ticket.setId(null);
        ticket.setRespostaSugerida(null);
        ticket.setRespostaFinal(null);
        ticket.setStatus(Status.ABERTO);
        boolean triado = aplicarTriagem(ticket);
        ticketRepository.save(ticket);
        return triado;
    }

    /** Refaz a triagem de um ticket existente. Lança IaIndisponivelException em caso de falha. */
    @Transactional
    public Ticket retriar(Long id) {
        Ticket ticket = buscar(id);
        TriagemIA triagem = ia.triar(ticket);
        copiarTriagem(triagem, ticket);
        return ticketRepository.save(ticket);
    }

    /** Gera (e guarda) uma sugestão de resposta usando a base de conhecimento. */
    @Transactional
    public Ticket gerarSugestaoResposta(Long id) {
        Ticket ticket = buscar(id);
        List<Artigo> artigos = artigosRelevantes(ticket, 3);
        ticket.setRespostaSugerida(ia.sugerirResposta(ticket, artigos));
        if (ticket.getStatus() == Status.ABERTO) {
            ticket.setStatus(Status.EM_ANDAMENTO);
        }
        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket responder(Long id, String resposta, Status novoStatus) {
        Ticket ticket = buscar(id);
        ticket.setRespostaFinal(resposta);
        ticket.setRespostaSugerida(null); // a sugestão já foi revisada e aproveitada
        if (novoStatus != null) {
            ticket.setStatus(novoStatus);
        }
        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket alterarStatus(Long id, Status novoStatus) {
        Ticket ticket = buscar(id);
        ticket.setStatus(novoStatus);
        return ticketRepository.save(ticket);
    }

    /** Transforma um ticket resolvido em artigo da base de conhecimento. */
    @Transactional
    public Artigo gerarArtigo(Long id) {
        Ticket ticket = buscar(id);
        if (ticket.getRespostaFinal() == null || ticket.getRespostaFinal().isBlank()) {
            throw new IllegalStateException("Registre a resposta final antes de gerar um artigo.");
        }
        ArtigoGerado gerado = ia.gerarArtigo(ticket);
        Artigo artigo = new Artigo();
        artigo.setTitulo(limitar(gerado.titulo(), 200));
        artigo.setConteudo(limitar(gerado.conteudo(), 8000));
        artigo.setCategoria(ticket.getCategoria() != null ? ticket.getCategoria() : Categoria.OUTROS);
        artigo.setGeradoPorIa(true);
        artigo.setTicketOrigemId(ticket.getId());
        return artigoRepository.save(artigo);
    }

    @Transactional
    public void excluir(Long id) {
        ticketRepository.deleteById(id);
    }

    /** Consolida contagens por status, prioridade, categoria e sentimento. */
    @Transactional(readOnly = true)
    public Estatisticas estatisticas() {
        Map<Status, Long> porStatus = new EnumMap<>(Status.class);
        for (Status s : Status.values()) porStatus.put(s, ticketRepository.countByStatus(s));

        Map<Prioridade, Long> porPrioridade = new EnumMap<>(Prioridade.class);
        for (Prioridade p : Prioridade.values()) porPrioridade.put(p, ticketRepository.countByPrioridade(p));

        Map<Categoria, Long> porCategoria = new EnumMap<>(Categoria.class);
        for (Categoria c : Categoria.values()) porCategoria.put(c, ticketRepository.countByCategoria(c));

        Map<Sentimento, Long> porSentimento = new EnumMap<>(Sentimento.class);
        for (Sentimento s : Sentimento.values()) porSentimento.put(s, ticketRepository.countBySentimento(s));

        return new Estatisticas(ticketRepository.count(), porStatus, porPrioridade, porCategoria, porSentimento);
    }

    public List<Ticket> recentes() {
        return ticketRepository.findTop10ByOrderByCriadoEmDesc();
    }

    @Transactional(readOnly = true)
    public String relatorioExecutivo() {
        List<Ticket> abertos = ticketRepository.findTop20ByStatusInOrderByCriadoEmDesc(
                List.of(Status.ABERTO, Status.EM_ANDAMENTO));
        return ia.relatorioExecutivo(estatisticas(), abertos);
    }

    /**
     * Recuperação simples para o RAG: artigos da mesma categoria + artigos que contenham
     * as tags/palavras do ticket, ordenados pela quantidade de termos encontrados.
     */
    public List<Artigo> artigosRelevantes(Ticket ticket, int limite) {
        Map<Long, Artigo> artigos = new LinkedHashMap<>();
        Map<Long, Integer> pontuacao = new HashMap<>();

        if (ticket.getCategoria() != null) {
            for (Artigo a : artigoRepository.findByCategoriaOrderByCriadoEmDesc(ticket.getCategoria())) {
                artigos.put(a.getId(), a);
                pontuacao.merge(a.getId(), 2, Integer::sum);
            }
        }
        for (String termo : termosDeBusca(ticket)) {
            for (Artigo a : artigoRepository.buscarPorTermo(termo)) {
                artigos.put(a.getId(), a);
                pontuacao.merge(a.getId(), 1, Integer::sum);
            }
        }
        return artigos.values().stream()
                .sorted(Comparator.comparing((Artigo a) -> pontuacao.get(a.getId())).reversed())
                .limit(limite)
                .toList();
    }

    // ---------- auxiliares ----------

    private boolean aplicarTriagem(Ticket ticket) {
        try {
            copiarTriagem(ia.triar(ticket), ticket);
            return true;
        } catch (IaIndisponivelException e) {
            log.warn("Ticket salvo sem triagem por IA: {}", e.getMessage());
            ticket.setCategoria(Categoria.OUTROS);
            ticket.setPrioridade(Prioridade.MEDIA);
            ticket.setSentimento(Sentimento.NEUTRO);
            ticket.setTriadoPorIa(false);
            return false;
        }
    }

    private void copiarTriagem(TriagemIA t, Ticket ticket) {
        ticket.setCategoria(t.categoria() != null ? t.categoria() : Categoria.OUTROS);
        ticket.setPrioridade(t.prioridade() != null ? t.prioridade() : Prioridade.MEDIA);
        ticket.setSentimento(t.sentimento() != null ? t.sentimento() : Sentimento.NEUTRO);
        ticket.setResumoIa(limitar(t.resumo(), 1000));
        ticket.setTags(t.tags() == null ? null : limitar(String.join(", ", t.tags()), 500));
        ticket.setTriadoPorIa(true);
    }

    private Set<String> termosDeBusca(Ticket ticket) {
        Set<String> termos = new LinkedHashSet<>(ticket.getListaTags());
        String texto = (ticket.getTitulo() + " " + ticket.getDescricao()).toLowerCase();
        for (String palavra : texto.split("[^\\p{L}\\p{N}]+")) {
            if (palavra.length() >= 5 && !STOPWORDS.contains(palavra)) termos.add(palavra);
        }
        return termos.stream().limit(12).collect(LinkedHashSet::new, Set::add, Set::addAll);
    }

    private static String limitar(String texto, int max) {
        if (texto == null) return null;
        return texto.length() <= max ? texto : texto.substring(0, max);
    }
}
