package org.iftm.modelo_api_rest.entities;

import org.iftm.modelo_api_rest.entities.enums.StatusLivro;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Título do acervo. Controla o total de exemplares e quantos estão livres na estante.
 */
@Entity
@Table(name = "tb_livro")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_livro")
    private Long codigo;

    @Column(length = 20)
    private String isbn;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(nullable = false, length = 150)
    private String autor;

    @Column(length = 80)
    private String categoria;

    @Column(length = 100)
    private String editora;

    @Column(name = "ano_publicacao")
    private Integer anoPublicacao;

    /** Total de exemplares que a biblioteca possui. */
    @Column(name = "quantidade_exemplares", nullable = false)
    private int quantidadeExemplares;

    /** Exemplares livres para empréstimo neste momento. */
    @Column(name = "exemplares_disponiveis", nullable = false)
    private int exemplaresDisponiveis;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusLivro status = StatusLivro.DISPONIVEL;

    public Livro() {
    }

    // ---------- Regras de domínio ----------

    public int getExemplaresEmprestados() {
        return quantidadeExemplares - exemplaresDisponiveis;
    }

    public boolean isEmManutencao() {
        return status == StatusLivro.EM_MANUTENCAO;
    }

    /** Retira um exemplar da estante (empréstimo). */
    public void retirarExemplar() {
        if (isEmManutencao()) {
            throw new RegraNegocioException("O livro \"" + titulo + "\" está em manutenção.");
        }
        if (exemplaresDisponiveis <= 0) {
            throw new RegraNegocioException("Não há exemplares disponíveis de \"" + titulo + "\".");
        }
        exemplaresDisponiveis--;
        recalcularStatus();
    }

    /** Devolve um exemplar à estante. */
    public void devolverExemplar() {
        if (exemplaresDisponiveis < quantidadeExemplares) {
            exemplaresDisponiveis++;
        }
        recalcularStatus();
    }

    /**
     * Altera o total de exemplares mantendo coerente a quantidade disponível.
     * Não permite reduzir abaixo do número de exemplares que estão emprestados.
     */
    public void alterarQuantidadeExemplares(int novoTotal) {
        int emprestados = getExemplaresEmprestados();
        if (novoTotal < emprestados) {
            throw new RegraNegocioException(
                    "Existem " + emprestados + " exemplares emprestados; o total não pode ser menor que isso.");
        }
        this.quantidadeExemplares = novoTotal;
        this.exemplaresDisponiveis = novoTotal - emprestados;
        recalcularStatus();
    }

    public void colocarEmManutencao(boolean manutencao) {
        this.status = manutencao ? StatusLivro.EM_MANUTENCAO : null;
        recalcularStatus();
    }

    private void recalcularStatus() {
        if (status == StatusLivro.EM_MANUTENCAO) {
            return;
        }
        status = exemplaresDisponiveis > 0 ? StatusLivro.DISPONIVEL : StatusLivro.INDISPONIVEL;
    }

    // ---------- Getters e setters ----------

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getEditora() {
        return editora;
    }

    public void setEditora(String editora) {
        this.editora = editora;
    }

    public Integer getAnoPublicacao() {
        return anoPublicacao;
    }

    public void setAnoPublicacao(Integer anoPublicacao) {
        this.anoPublicacao = anoPublicacao;
    }

    public int getQuantidadeExemplares() {
        return quantidadeExemplares;
    }

    public int getExemplaresDisponiveis() {
        return exemplaresDisponiveis;
    }

    public StatusLivro getStatus() {
        return status;
    }
}
