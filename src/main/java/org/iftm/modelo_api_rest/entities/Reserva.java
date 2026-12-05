package org.iftm.modelo_api_rest.entities;

import java.time.LocalDateTime;

import org.iftm.modelo_api_rest.entities.enums.StatusReserva;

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
 * Fila de espera por um título sem exemplares disponíveis.
 * Quando o leitor que reservou retira o livro, a reserva passa para ATENDIDA.
 */
@Entity
@Table(name = "tb_reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_reserva")
    private Long codigoReserva;

    @Column(name = "data_reserva", nullable = false)
    private LocalDateTime dataReserva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private StatusReserva status = StatusReserva.ATIVA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codigo_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codigo_livro", nullable = false)
    private Livro livro;

    public Reserva() {
    }

    public Reserva(Usuario usuario, Livro livro, LocalDateTime dataReserva) {
        this.usuario = usuario;
        this.livro = livro;
        this.dataReserva = dataReserva;
    }

    public boolean isAtiva() {
        return status == StatusReserva.ATIVA;
    }

    public void atender() {
        this.status = StatusReserva.ATENDIDA;
    }

    public void cancelar() {
        this.status = StatusReserva.CANCELADA;
    }

    public Long getCodigoReserva() {
        return codigoReserva;
    }

    public LocalDateTime getDataReserva() {
        return dataReserva;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Livro getLivro() {
        return livro;
    }
}
