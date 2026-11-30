package br.com.suporteia.ai;

import br.com.suporteia.model.Categoria;
import br.com.suporteia.model.Prioridade;
import br.com.suporteia.model.Sentimento;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

/**
 * Saída estruturada da triagem. O Spring AI gera um JSON Schema a partir deste record,
 * instrui o modelo a responder nesse formato e converte a resposta automaticamente.
 */
public record TriagemIA(

        @JsonPropertyDescription("Categoria que melhor descreve o chamado")
        Categoria categoria,

        @JsonPropertyDescription("Prioridade: CRITICA = sistema parado/perda financeira/muitos usuários; "
                + "ALTA = impede o trabalho de um usuário; MEDIA = incômodo com alternativa; BAIXA = dúvida ou sugestão")
        Prioridade prioridade,

        @JsonPropertyDescription("Sentimento do cliente percebido no texto")
        Sentimento sentimento,

        @JsonPropertyDescription("Resumo objetivo do problema em até 2 frases, em português")
        String resumo,

        @JsonPropertyDescription("De 2 a 5 palavras-chave curtas, em minúsculas, que ajudem a buscar o assunto")
        List<String> tags
) {
}
