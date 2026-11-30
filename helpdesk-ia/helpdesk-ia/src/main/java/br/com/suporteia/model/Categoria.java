package br.com.suporteia.model;

public enum Categoria {
    ACESSO_LOGIN("Acesso / Login"),
    FINANCEIRO("Financeiro / Cobrança"),
    ERRO_SISTEMA("Erro no sistema"),
    DUVIDA_USO("Dúvida de uso"),
    SUGESTAO("Sugestão de melhoria"),
    OUTROS("Outros");

    private final String descricao;

    Categoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
