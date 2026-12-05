package org.iftm.modelo_api_rest.dto;

import java.math.BigDecimal;
import java.util.List;

import org.iftm.modelo_api_rest.dto.ReservaDtos.ReservaResponse;

public final class PortalDtos {

    private PortalDtos() {
    }

    /** Visão consolidada do leitor logado (empréstimos, multas, alertas de prazo RF11 e reservas). */
    public record PainelLeitorResponse(
            BigDecimal multasPendentes,
            boolean bloqueado,
            List<String> notificacoesPrazo,
            List<ItemEmprestimoResponse> emprestimosAtivos,
            List<ItemEmprestimoResponse> historicoDevolucoes,
            List<ReservaResponse> reservas) {
    }
}
