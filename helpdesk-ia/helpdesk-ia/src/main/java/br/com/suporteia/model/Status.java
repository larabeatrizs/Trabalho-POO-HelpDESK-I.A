package br.com.suporteia.model;

public enum Status {
    ABERTO("Aberto", "primary"),
    EM_ANDAMENTO("Em andamento", "warning"),
    RESOLVIDO("Resolvido", "success"),
    FECHADO("Fechado", "dark");

    private final String descricao;
    private final String cor;

    Status(String descricao, String cor) {
        this.descricao = descricao;
        this.cor = cor;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCor() {
        return cor;
    }
}
