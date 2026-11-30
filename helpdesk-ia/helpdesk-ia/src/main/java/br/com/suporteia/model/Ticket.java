package br.com.suporteia.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * Chamado de suporte aberto por um cliente.
 * Os campos categoria, prioridade, sentimento, resumoIa e tags são preenchidos pela IA (triagem).
 */
@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o título")
    @Size(max = 150, message = "Máximo de 150 caracteres")
    @Column(nullable = false, length = 150)
    private String titulo;

    @NotBlank(message = "Descreva o problema")
    @Size(max = 4000, message = "Máximo de 4000 caracteres")
    @Column(nullable = false, length = 4000)
    private String descricao;

    @NotBlank(message = "Informe o nome do cliente")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String cliente;

    @NotBlank(message = "Informe o e-mail")
    @Email(message = "E-mail inválido")
    @Column(nullable = false, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.ABERTO;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Categoria categoria;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Prioridade prioridade;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Sentimento sentimento;

    @Column(length = 1000)
    private String resumoIa;

    /** Tags separadas por vírgula. */
    @Column(length = 500)
    private String tags;

    @Column(length = 5000)
    private String respostaSugerida;

    @Column(length = 5000)
    private String respostaFinal;

    private boolean triadoPorIa;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    @PrePersist
    void prePersist() {
        criadoEm = LocalDateTime.now();
        atualizadoEm = criadoEm;
    }

    @PreUpdate
    void preUpdate() {
        atualizadoEm = LocalDateTime.now();
    }

    public List<String> getListaTags() {
        if (tags == null || tags.isBlank()) return List.of();
        return Arrays.stream(tags.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }

    // ---------- getters e setters ----------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }

    public Sentimento getSentimento() { return sentimento; }
    public void setSentimento(Sentimento sentimento) { this.sentimento = sentimento; }

    public String getResumoIa() { return resumoIa; }
    public void setResumoIa(String resumoIa) { this.resumoIa = resumoIa; }

    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }

    public String getRespostaSugerida() { return respostaSugerida; }
    public void setRespostaSugerida(String respostaSugerida) { this.respostaSugerida = respostaSugerida; }

    public String getRespostaFinal() { return respostaFinal; }
    public void setRespostaFinal(String respostaFinal) { this.respostaFinal = respostaFinal; }

    public boolean isTriadoPorIa() { return triadoPorIa; }
    public void setTriadoPorIa(boolean triadoPorIa) { this.triadoPorIa = triadoPorIa; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }

    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public void setAtualizadoEm(LocalDateTime atualizadoEm) { this.atualizadoEm = atualizadoEm; }
}
