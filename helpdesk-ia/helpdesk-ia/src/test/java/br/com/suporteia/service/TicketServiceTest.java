package br.com.suporteia.service;

import br.com.suporteia.ai.IaIndisponivelException;
import br.com.suporteia.ai.SuporteIaService;
import br.com.suporteia.ai.TriagemIA;
import br.com.suporteia.model.*;
import br.com.suporteia.repository.ArtigoRepository;
import br.com.suporteia.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Testa as regras do serviço com a IA simulada (sem chamar o provedor real). */
class TicketServiceTest {

    private TicketRepository ticketRepository;
    private SuporteIaService ia;
    private TicketService service;

    @BeforeEach
    void setUp() {
        ticketRepository = mock(TicketRepository.class);
        ArtigoRepository artigoRepository = mock(ArtigoRepository.class);
        ia = mock(SuporteIaService.class);
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));
        service = new TicketService(ticketRepository, artigoRepository, ia);
    }

    private Ticket novoTicket() {
        Ticket t = new Ticket();
        t.setTitulo("Sistema fora do ar");
        t.setDescricao("Ninguém da empresa consegue acessar desde as 8h.");
        t.setCliente("Ana");
        t.setEmail("ana@empresa.com");
        return t;
    }

    @Test
    void abrirAplicaTriagemDaIa() {
        when(ia.triar(any())).thenReturn(new TriagemIA(
                Categoria.ERRO_SISTEMA, Prioridade.CRITICA, Sentimento.NEGATIVO,
                "Sistema indisponível para toda a empresa.", List.of("indisponibilidade", "acesso")));

        Ticket t = novoTicket();
        boolean triado = service.abrir(t);

        assertThat(triado).isTrue();
        assertThat(t.getPrioridade()).isEqualTo(Prioridade.CRITICA);
        assertThat(t.getCategoria()).isEqualTo(Categoria.ERRO_SISTEMA);
        assertThat(t.getTags()).isEqualTo("indisponibilidade, acesso");
        assertThat(t.isTriadoPorIa()).isTrue();
        verify(ticketRepository).save(t);
    }

    @Test
    void abrirSalvaTicketMesmoQuandoIaFalha() {
        when(ia.triar(any())).thenThrow(new IaIndisponivelException("sem chave", null));

        Ticket t = novoTicket();
        boolean triado = service.abrir(t);

        assertThat(triado).isFalse();
        assertThat(t.getStatus()).isEqualTo(Status.ABERTO);
        assertThat(t.getPrioridade()).isEqualTo(Prioridade.MEDIA);
        assertThat(t.getCategoria()).isEqualTo(Categoria.OUTROS);
        assertThat(t.isTriadoPorIa()).isFalse();
        verify(ticketRepository).save(t);
    }
}
