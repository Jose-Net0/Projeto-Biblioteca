package org.iftm.modelo_api_rest.services;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.iftm.modelo_api_rest.entities.RegraEmprestimo;
import org.junit.jupiter.api.Test;

class CalculadoraEmprestimoTest {

    private final CalculadoraEmprestimo calculadora = new CalculadoraEmprestimo();

    @Test
    void deveSomarDiasUteisIgnorandoSabadoEDomingo() {
        // 2026-12-04 é sexta-feira; +3 dias úteis = quarta-feira 2026-12-09
        LocalDate sexta = LocalDate.of(2026, 12, 4);
        assertThat(calculadora.somarDiasUteis(sexta, 3)).isEqualTo(LocalDate.of(2026, 12, 9));
    }

    @Test
    void naoDeveGerarMultaQuandoDevolvidoNoPrazo() {
        RegraEmprestimo regra = regra("2.00", "50.00");
        LocalDate prevista = LocalDate.of(2026, 5, 10);
        assertThat(calculadora.calcularMulta(prevista, prevista, regra)).isEqualByComparingTo("0.00");
    }

    @Test
    void deveCalcularMultaRespeitandoTetoMaximo() {
        RegraEmprestimo regra = regra("2.50", "10.00");
        LocalDate prevista = LocalDate.of(2026, 5, 1);

        assertThat(calculadora.calcularMulta(prevista, prevista.plusDays(3), regra))
                .isEqualByComparingTo("7.50");
        assertThat(calculadora.calcularMulta(prevista, prevista.plusDays(20), regra))
                .isEqualByComparingTo("10.00");
    }

    private RegraEmprestimo regra(String porDia, String teto) {
        RegraEmprestimo r = new RegraEmprestimo();
        r.setMultaPorDia(new BigDecimal(porDia));
        r.setMultaMax(new BigDecimal(teto));
        return r;
    }
}
