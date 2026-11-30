package br.com.suporteia.model;

public enum Sentimento {
    POSITIVO("Positivo", "😊"),
    NEUTRO("Neutro", "😐"),
    NEGATIVO("Negativo", "🙁"),
    MUITO_NEGATIVO("Muito negativo", "😡");

    private final String descricao;
    private final String emoji;

    Sentimento(String descricao, String emoji) {
        this.descricao = descricao;
        this.emoji = emoji;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getEmoji() {
        return emoji;
    }
}
