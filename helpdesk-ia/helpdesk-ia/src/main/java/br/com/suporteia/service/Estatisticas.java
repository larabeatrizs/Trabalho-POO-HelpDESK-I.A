package br.com.suporteia.service;

import br.com.suporteia.model.Categoria;
import br.com.suporteia.model.Prioridade;
import br.com.suporteia.model.Sentimento;
import br.com.suporteia.model.Status;

import java.util.Map;
import java.util.stream.Collectors;

/** Números consolidados dos tickets, usados no dashboard, no relatório e pelo assistente. */
public record Estatisticas(
        long total,
        Map<Status, Long> porStatus,
        Map<Prioridade, Long> porPrioridade,
        Map<Categoria, Long> porCategoria,
        Map<Sentimento, Long> porSentimento
) {

    public long emAberto() {
        return porStatus.getOrDefault(Status.ABERTO, 0L) + porStatus.getOrDefault(Status.EM_ANDAMENTO, 0L);
    }

    public long resolvidos() {
        return porStatus.getOrDefault(Status.RESOLVIDO, 0L) + porStatus.getOrDefault(Status.FECHADO, 0L);
    }

    public long criticos() {
        return porPrioridade.getOrDefault(Prioridade.CRITICA, 0L);
    }

    /** Percentual (0-100) de um valor em relação ao total, para as barras do dashboard. */
    public int percentual(Long valor) {
        if (total == 0 || valor == null) return 0;
        return (int) Math.round(valor * 100.0 / total);
    }

    public String porStatusTexto() {
        return porStatus.entrySet().stream()
                .map(e -> e.getKey().getDescricao() + "=" + e.getValue()).collect(Collectors.joining(", "));
    }

    public String porPrioridadeTexto() {
        return porPrioridade.entrySet().stream()
                .map(e -> e.getKey().getDescricao() + "=" + e.getValue()).collect(Collectors.joining(", "));
    }

    public String porCategoriaTexto() {
        return porCategoria.entrySet().stream()
                .map(e -> e.getKey().getDescricao() + "=" + e.getValue()).collect(Collectors.joining(", "));
    }

    public String porSentimentoTexto() {
        return porSentimento.entrySet().stream()
                .map(e -> e.getKey().getDescricao() + "=" + e.getValue()).collect(Collectors.joining(", "));
    }
}
