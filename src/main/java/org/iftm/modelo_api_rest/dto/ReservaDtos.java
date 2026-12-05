package org.iftm.modelo_api_rest.dto;

import java.time.LocalDateTime;

import org.iftm.modelo_api_rest.entities.Reserva;
import org.iftm.modelo_api_rest.entities.enums.StatusReserva;

import jakarta.validation.constraints.NotNull;

public final class ReservaDtos {

    private ReservaDtos() {
    }

    public record ReservaRequest(
            @NotNull(message = "Informe o leitor") Long usuarioId,
            @NotNull(message = "Informe o livro") Long livroId) {
    }

    public record ReservaPortalRequest(
            @NotNull(message = "Informe o livro") Long livroId) {
    }

    public record ReservaResponse(
            Long codigoReserva,
            LocalDateTime dataReserva,
            StatusReserva status,
            Long usuarioId,
            String usuarioNome,
            Long livroId,
            String livroTitulo,
            int exemplaresDisponiveis,
            Integer posicaoFila) {

        public static ReservaResponse from(Reserva r, Integer posicaoFila) {
            return new ReservaResponse(r.getCodigoReserva(), r.getDataReserva(), r.getStatus(),
                    r.getUsuario().getCodigoUsuario(), r.getUsuario().getNome(),
                    r.getLivro().getCodigo(), r.getLivro().getTitulo(), r.getLivro().getExemplaresDisponiveis(),
                    posicaoFila);
        }
    }
}
