package br.com.suporteia.web;

import br.com.suporteia.ai.AssistenteService;
import br.com.suporteia.ai.IaIndisponivelException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
public class AssistenteController {

    public record Pergunta(String conversaId, String mensagem) {
    }

    public record Resposta(String resposta) {
    }

    private final AssistenteService assistente;

    public AssistenteController(AssistenteService assistente) {
        this.assistente = assistente;
    }

    @GetMapping("/assistente")
    public String pagina() {
        return "assistente";
    }

    /** Endpoint REST chamado pelo JavaScript da página de chat. */
    @PostMapping("/api/assistente")
    @ResponseBody
    public ResponseEntity<?> conversar(@RequestBody Pergunta pergunta) {
        if (pergunta.mensagem() == null || pergunta.mensagem().isBlank()
                || pergunta.conversaId() == null || pergunta.conversaId().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("erro", "Mensagem e conversaId são obrigatórios."));
        }
        try {
            return ResponseEntity.ok(new Resposta(assistente.conversar(pergunta.conversaId(), pergunta.mensagem())));
        } catch (IaIndisponivelException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("erro", e.getMessage()));
        }
    }

    @DeleteMapping("/api/assistente/{conversaId}")
    @ResponseBody
    public ResponseEntity<Void> limpar(@PathVariable String conversaId) {
        assistente.limparConversa(conversaId);
        return ResponseEntity.noContent().build();
    }
}
