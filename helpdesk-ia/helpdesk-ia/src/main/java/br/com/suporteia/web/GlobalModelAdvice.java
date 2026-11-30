package br.com.suporteia.web;

import br.com.suporteia.model.Categoria;
import br.com.suporteia.model.Prioridade;
import br.com.suporteia.model.Sentimento;
import br.com.suporteia.model.Status;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

import java.util.NoSuchElementException;

/** Disponibiliza as listas de enums para todos os templates e trata "não encontrado". */
@ControllerAdvice(basePackages = "br.com.suporteia.web")
public class GlobalModelAdvice {

    @ModelAttribute("statusList")
    public Status[] statusList() { return Status.values(); }

    @ModelAttribute("prioridadeList")
    public Prioridade[] prioridadeList() { return Prioridade.values(); }

    @ModelAttribute("categoriaList")
    public Categoria[] categoriaList() { return Categoria.values(); }

    @ModelAttribute("sentimentoList")
    public Sentimento[] sentimentoList() { return Sentimento.values(); }

    @ExceptionHandler(NoSuchElementException.class)
    public ModelAndView naoEncontrado(NoSuchElementException e) {
        ModelAndView mv = new ModelAndView("erro");
        mv.addObject("mensagem", e.getMessage());
        mv.setStatus(org.springframework.http.HttpStatus.NOT_FOUND);
        return mv;
    }
}
