package org.iftm.modelo_api_rest.services;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.iftm.modelo_api_rest.entities.RegraEmprestimo;
import org.springframework.stereotype.Component;

/**
 * Cálculos puros (sem acesso a banco) de prazos e multas.
 * Isolados aqui para serem facilmente testados por testes unitários.
 */
@Component
public class CalculadoraEmprestimo {

    /** Soma dias úteis a uma data, ignorando sábados e domingos. */
    public LocalDate somarDiasUteis(LocalDate inicio, int diasUteis) {
        LocalDate data = inicio;
        int adicionados = 0;
        while (adicionados < diasUteis) {
            data = data.plusDays(1);
            if (data.getDayOfWeek() != DayOfWeek.SATURDAY && data.getDayOfWeek() != DayOfWeek.SUNDAY) {
                adicionados++;
            }
        }
        return data;
    }

    /** Dias corridos de atraso (0 se devolvido no prazo). */
    public long diasDeAtraso(LocalDate dataPrevista, LocalDate dataDevolucao) {
        return Math.max(0, ChronoUnit.DAYS.between(dataPrevista, dataDevolucao));
    }

    /** Multa = dias de atraso × valor diário, limitada ao teto definido na regra. */
    public BigDecimal calcularMulta(LocalDate dataPrevista, LocalDate dataDevolucao, RegraEmprestimo regra) {
        long dias = diasDeAtraso(dataPrevista, dataDevolucao);
        if (dias == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal multa = regra.getMultaPorDia().multiply(BigDecimal.valueOf(dias));
        return multa.min(regra.getMultaMax());
    }
}
