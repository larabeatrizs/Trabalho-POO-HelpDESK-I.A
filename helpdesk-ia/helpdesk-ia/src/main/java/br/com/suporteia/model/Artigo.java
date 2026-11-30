package br.com.suporteia.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Artigo da base de conhecimento. É usado como contexto (RAG simples)
 * quando a IA redige respostas aos clientes.
 */
@Entity
@Table(name = "artigos")
public class Artigo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o título")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String titulo;

    @NotBlank(message = "Informe o conteúdo")
    @Size(max = 8000)
    @Column(nullable = false, length = 8000)
    private String conteudo;

    @NotNull(message = "Escolha a categoria")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria;

    /** true quando o artigo foi gerado pela IA a partir de um ticket. */
    private boolean geradoPorIa;

    private Long ticketOrigemId;

    private LocalDateTime criadoEm;

    @PrePersist
    void prePersist() {
        criadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public boolean isGeradoPorIa() { return geradoPorIa; }
    public void setGeradoPorIa(boolean geradoPorIa) { this.geradoPorIa = geradoPorIa; }

    public Long getTicketOrigemId() { return ticketOrigemId; }
    public void setTicketOrigemId(Long ticketOrigemId) { this.ticketOrigemId = ticketOrigemId; }

    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
