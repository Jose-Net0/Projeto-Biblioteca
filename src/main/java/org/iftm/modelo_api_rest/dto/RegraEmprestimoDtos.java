package org.iftm.modelo_api_rest.dto;

import java.math.BigDecimal;

import org.iftm.modelo_api_rest.entities.RegraEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public final class RegraEmprestimoDtos {

    private RegraEmprestimoDtos() {
    }

    public record RegraEmprestimoRequest(
            @NotNull @Min(value = 1, message = "Prazo deve ser de pelo menos 1 dia") @Max(90) Integer prazoDias,
            @NotNull @DecimalMin(value = "0.00", message = "Multa diária não pode ser negativa") BigDecimal multaPorDia,
            @NotNull @DecimalMin(value = "0.00", message = "Multa máxima não pode ser negativa") BigDecimal multaMax,
            @NotNull @Min(value = 1, message = "Limite deve ser de pelo menos 1 livro") @Max(50) Integer limiteEmprestimos,
            @NotNull @Min(value = 0) @Max(10) Integer limiteRenovacoes,
            @NotNull Boolean ativa) {
    }

    public record RegraEmprestimoResponse(
            Long codigo,
            TipoUsuario tipoUsuario,
            int prazoDias,
            BigDecimal multaPorDia,
            BigDecimal multaMax,
            int limiteEmprestimos,
            int limiteRenovacoes,
            boolean ativa) {

        public static RegraEmprestimoResponse from(RegraEmprestimo r) {
            return new RegraEmprestimoResponse(r.getCodigoRegraEmprestimo(), r.getTipoUsuario(), r.getPrazoDias(),
                    r.getMultaPorDia(), r.getMultaMax(), r.getLimiteEmprestimos(), r.getLimiteRenovacoes(),
                    r.isAtiva());
        }
    }
}
