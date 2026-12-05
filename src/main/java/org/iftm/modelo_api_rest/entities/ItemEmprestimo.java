package org.iftm.modelo_api_rest.entities;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Exemplar de um livro dentro de um empréstimo. É a unidade devolvida, renovada e multada.
 */
@Entity
@Table(name = "tb_item_emprestimo")
public class ItemEmprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_item_emprestimo")
    private Long codigoItemEmprestimo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fk_emprestimo", nullable = false)
    private Emprestimo emprestimo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fk_livro", nullable = false)
    private Livro livro;

    @Column(name = "data_devolucao_prevista", nullable = false)
    private LocalDate dataDevolucaoPrevista;

    @Column(name = "data_devolucao_real")
    private LocalDate dataDevolucaoReal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusItemEmprestimo status = StatusItemEmprestimo.EMPRESTADO;

    @Column(name = "multa_gerada", nullable = false, precision = 10, scale = 2)
    private BigDecimal multaGerada = BigDecimal.ZERO;

    @Column(name = "multa_paga", nullable = false)
    private boolean multaPaga = false;

    @Column(nullable = false)
    private int renovacoes = 0;

    public ItemEmprestimo() {
    }

    public ItemEmprestimo(Livro livro, LocalDate dataDevolucaoPrevista) {
        this.livro = livro;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }

    // ---------- Regras de domínio ----------

    public boolean isAtivo() {
        return status == StatusItemEmprestimo.EMPRESTADO;
    }

    public boolean isAtrasado(LocalDate hoje) {
        return isAtivo() && dataDevolucaoPrevista.isBefore(hoje);
    }

    public boolean isMultaPendente() {
        return multaGerada.signum() > 0 && !multaPaga;
    }

    public void registrarDevolucao(LocalDate dataDevolucao, BigDecimal multa) {
        this.status = StatusItemEmprestimo.DEVOLVIDO;
        this.dataDevolucaoReal = dataDevolucao;
        this.multaGerada = multa;
        this.multaPaga = multa.signum() == 0;
    }

    public void renovar(LocalDate novaDataPrevista) {
        this.dataDevolucaoPrevista = novaDataPrevista;
        this.renovacoes++;
    }

    public void quitarMulta() {
        this.multaPaga = true;
    }

    // ---------- Getters e setters ----------

    public Long getCodigoItemEmprestimo() {
        return codigoItemEmprestimo;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public void setEmprestimo(Emprestimo emprestimo) {
        this.emprestimo = emprestimo;
    }

    public Livro getLivro() {
        return livro;
    }

    public LocalDate getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }

    public LocalDate getDataDevolucaoReal() {
        return dataDevolucaoReal;
    }

    public StatusItemEmprestimo getStatus() {
        return status;
    }

    public BigDecimal getMultaGerada() {
        return multaGerada;
    }

    public boolean isMultaPaga() {
        return multaPaga;
    }

    public int getRenovacoes() {
        return renovacoes;
    }
}
