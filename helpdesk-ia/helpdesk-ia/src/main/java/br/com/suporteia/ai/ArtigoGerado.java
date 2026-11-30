package br.com.suporteia.ai;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

/** Saída estruturada usada para transformar um ticket resolvido em artigo da base de conhecimento. */
public record ArtigoGerado(

        @JsonPropertyDescription("Título claro do artigo, no formato de pergunta ou 'Como ...'")
        String titulo,

        @JsonPropertyDescription("Conteúdo do artigo em Markdown: contexto do problema, causa provável e passo a passo da solução. "
                + "Sem dados pessoais do cliente.")
        String conteudo
) {
}
