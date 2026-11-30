package br.com.suporteia.web;

import br.com.suporteia.model.Artigo;
import br.com.suporteia.repository.ArtigoRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/artigos")
public class ArtigoController {

    private final ArtigoRepository artigoRepository;

    public ArtigoController(ArtigoRepository artigoRepository) {
        this.artigoRepository = artigoRepository;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("artigos", (q == null || q.isBlank())
                ? artigoRepository.findAllByOrderByCriadoEmDesc()
                : artigoRepository.buscarPorTermo(q.trim()));
        model.addAttribute("q", q);
        return "artigos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("artigo", new Artigo());
        return "artigos/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("artigo", artigoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Artigo " + id + " não encontrado")));
        return "artigos/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("artigo") Artigo artigo, BindingResult result, RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "artigos/form";
        }
        if (artigo.getId() != null) {
            // preserva campos que não estão no formulário
            artigoRepository.findById(artigo.getId()).ifPresent(original -> {
                artigo.setCriadoEm(original.getCriadoEm());
                artigo.setGeradoPorIa(original.isGeradoPorIa());
                artigo.setTicketOrigemId(original.getTicketOrigemId());
            });
        }
        artigoRepository.save(artigo);
        ra.addFlashAttribute("sucesso", "Artigo salvo.");
        return "redirect:/artigos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        artigoRepository.deleteById(id);
        ra.addFlashAttribute("sucesso", "Artigo excluído.");
        return "redirect:/artigos";
    }
}
