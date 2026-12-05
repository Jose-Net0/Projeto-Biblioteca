package org.iftm.modelo_api_rest.dto;

import java.math.BigDecimal;
import java.util.List;

/** Indicadores exibidos na tela inicial do painel. */
public record DashboardResponse(
        long totalTitulos,
        long totalExemplares,
        long exemplaresDisponiveis,
        long leitoresAtivos,
        long emprestimosAtivos,
        long emprestimosAtrasados,
        long reservasAtivas,
        long bloqueiosVigentes,
        BigDecimal multasPendentes,
        List<ItemEmprestimoResponse> atrasados,
        List<EmprestimoResponse> recentes) {
}
