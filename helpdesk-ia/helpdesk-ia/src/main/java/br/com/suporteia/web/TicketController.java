package br.com.suporteia.web;

import br.com.suporteia.ai.IaIndisponivelException;
import br.com.suporteia.model.*;
import br.com.suporteia.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) Status status,
                         @RequestParam(required = false) Prioridade prioridade,
                         @RequestParam(required = false) Categoria categoria,
                         Model model) {
        model.addAttribute("tickets", ticketService.filtrar(status, prioridade, categoria));
        model.addAttribute("fStatus", status);
        model.addAttribute("fPrioridade", prioridade);
        model.addAttribute("fCategoria", categoria);
        return "tickets/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("ticket", new Ticket());
        return "tickets/form";
    }

    @PostMapping
    public String abrir(@Valid @ModelAttribute("ticket") Ticket ticket, BindingResult result,
                        RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "tickets/form";
        }
        boolean triado = ticketService.abrir(ticket);
        if (triado) {
            ra.addFlashAttribute("sucesso", "Ticket #" + ticket.getId() + " aberto e classificado pela IA.");
        } else {
            ra.addFlashAttribute("aviso", "Ticket #" + ticket.getId()
                    + " aberto, mas a IA não respondeu: a triagem recebeu valores padrão. Tente \"Refazer triagem\".");
        }
        return "redirect:/tickets/" + ticket.getId();
    }

    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Model model) {
        Ticket ticket = ticketService.buscar(id);
        model.addAttribute("ticket", ticket);
        model.addAttribute("artigosRelacionados", ticketService.artigosRelevantes(ticket, 3));
        return "tickets/detalhe";
    }

    @PostMapping("/{id}/triagem")
    public String retriar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            ticketService.retriar(id);
            ra.addFlashAttribute("sucesso", "Triagem refeita pela IA.");
        } catch (IaIndisponivelException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/sugestao")
    public String sugerir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            ticketService.gerarSugestaoResposta(id);
            ra.addFlashAttribute("sucesso", "Resposta sugerida gerada com base na base de conhecimento.");
        } catch (IaIndisponivelException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/tickets/" + id + "#resposta";
    }

    @PostMapping("/{id}/resposta")
    public String responder(@PathVariable Long id,
                            @RequestParam String respostaFinal,
                            @RequestParam(required = false) Status status,
                            RedirectAttributes ra) {
        if (respostaFinal == null || respostaFinal.isBlank()) {
            ra.addFlashAttribute("erro", "A resposta não pode ficar vazia.");
        } else {
            ticketService.responder(id, respostaFinal.trim(), status);
            ra.addFlashAttribute("sucesso", "Resposta registrada.");
        }
        return "redirect:/tickets/" + id;
    }

    @PostMapping("/{id}/artigo")
    public String gerarArtigo(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Artigo artigo = ticketService.gerarArtigo(id);
            ra.addFlashAttribute("sucesso", "Artigo \"" + artigo.getTitulo() + "\" criado na base de conhecimento.");
            return "redirect:/artigos/" + artigo.getId() + "/editar";
        } catch (IaIndisponivelException | IllegalStateException e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/tickets/" + id;
        }
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        ticketService.excluir(id);
        ra.addFlashAttribute("sucesso", "Ticket #" + id + " excluído.");
        return "redirect:/tickets";
    }
}
