package org.iftm.modelo_api_rest.entities;

import java.math.BigDecimal;

import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Política de empréstimo aplicada a cada tipo de usuário
 * (prazo em dias úteis, limite de livros simultâneos, renovações e multa).
 */
@Entity
@Table(name = "tb_regra_emprestimo")
public class RegraEmprestimo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_regra_emprestimo")
    private Long codigoRegraEmprestimo;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_usuario", nullable = false, unique = true, length = 20)
    private TipoUsuario tipoUsuario;

    /** Prazo de devolução, em dias úteis. */
    @Column(name = "prazo_dias", nullable = false)
    private int prazoDias;

    @Column(name = "multa_por_dia", nullable = false, precision = 10, scale = 2)
    private BigDecimal multaPorDia;

    @Column(name = "multa_max", nullable = false, precision = 10, scale = 2)
    private BigDecimal multaMax;

    @Column(name = "limite_emprestimos", nullable = false)
    private int limiteEmprestimos;

    @Column(name = "limite_renovacoes", nullable = false)
    private int limiteRenovacoes;

    @Column(nullable = false)
    private boolean ativa = true;

    public RegraEmprestimo() {
    }

    public Long getCodigoRegraEmprestimo() {
        return codigoRegraEmprestimo;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(TipoUsuario tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public int getPrazoDias() {
        return prazoDias;
    }

    public void setPrazoDias(int prazoDias) {
        this.prazoDias = prazoDias;
    }

    public BigDecimal getMultaPorDia() {
        return multaPorDia;
    }

    public void setMultaPorDia(BigDecimal multaPorDia) {
        this.multaPorDia = multaPorDia;
    }

    public BigDecimal getMultaMax() {
        return multaMax;
    }

    public void setMultaMax(BigDecimal multaMax) {
        this.multaMax = multaMax;
    }

    public int getLimiteEmprestimos() {
        return limiteEmprestimos;
    }

    public void setLimiteEmprestimos(int limiteEmprestimos) {
        this.limiteEmprestimos = limiteEmprestimos;
    }

    public int getLimiteRenovacoes() {
        return limiteRenovacoes;
    }

    public void setLimiteRenovacoes(int limiteRenovacoes) {
        this.limiteRenovacoes = limiteRenovacoes;
    }

    public boolean isAtiva() {
        return ativa;
    }

    public void setAtiva(boolean ativa) {
        this.ativa = ativa;
    }
}
