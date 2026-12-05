package org.iftm.modelo_api_rest.dto;

import java.time.LocalDate;

import org.iftm.modelo_api_rest.entities.Bloqueio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class BloqueioDtos {

    private BloqueioDtos() {
    }

    public record BloqueioRequest(
            @NotNull(message = "Informe o usuário") Long usuarioId,
            @NotBlank(message = "Motivo é obrigatório") @Size(max = 200) String motivo,
            LocalDate dataInicio,
            LocalDate dataFim) {
    }

    public record BloqueioResponse(
            Long codigoBloqueio,
            Long usuarioId,
            String usuarioNome,
            String motivo,
            LocalDate dataInicio,
            LocalDate dataFim,
            boolean revogado,
            boolean vigente) {

        public static BloqueioResponse from(Bloqueio b, LocalDate hoje) {
            return new BloqueioResponse(b.getCodigoBloqueio(), b.getUsuario().getCodigoUsuario(),
                    b.getUsuario().getNome(), b.getMotivo(), b.getDataInicio(), b.getDataFim(), b.isRevogado(),
                    b.isVigente(hoje));
        }
    }
}
