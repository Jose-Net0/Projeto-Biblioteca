package org.iftm.modelo_api_rest.entities;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Suspensão aplicada a um usuário (ex.: danificou um exemplar).
 * Enquanto vigente, o usuário não pode realizar empréstimos nem reservas.
 */
@Entity
@Table(name = "tb_bloqueio")
public class Bloqueio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_bloqueio")
    private Long codigoBloqueio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fk_usuario", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 200)
    private String motivo;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    /** Data final do bloqueio. Nulo = bloqueio por tempo indeterminado. */
    @Column(name = "data_fim")
    private LocalDate dataFim;

    /** Indica que o bloqueio foi encerrado manualmente antes do prazo. */
    @Column(nullable = false)
    private boolean revogado = false;

    public Bloqueio() {
    }

    public boolean isVigente(LocalDate hoje) {
        return !revogado
                && !dataInicio.isAfter(hoje)
                && (dataFim == null || !dataFim.isBefore(hoje));
    }

    public void revogar() {
        this.revogado = true;
    }

    public Long getCodigoBloqueio() {
        return codigoBloqueio;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public boolean isRevogado() {
        return revogado;
    }
}
