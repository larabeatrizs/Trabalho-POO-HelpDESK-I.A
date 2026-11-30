package br.com.suporteia.web;

import br.com.suporteia.ai.IaIndisponivelException;
import br.com.suporteia.service.TicketService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class DashboardController {

    private final TicketService ticketService;

    public DashboardController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("est", ticketService.estatisticas());
        model.addAttribute("recentes", ticketService.recentes());
        return "dashboard";
    }

    /** Gera o relatório executivo com IA e reapresenta o dashboard com o resultado. */
    @PostMapping("/relatorio")
    public String relatorio(Model model) {
        try {
            model.addAttribute("relatorio", ticketService.relatorioExecutivo());
        } catch (IaIndisponivelException e) {
            model.addAttribute("erro", e.getMessage());
        }
        return dashboard(model);
    }
}
