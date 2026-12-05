package org.iftm.modelo_api_rest.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.iftm.modelo_api_rest.entities.Emprestimo;
import org.iftm.modelo_api_rest.entities.ItemEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;

public record ItemEmprestimoResponse(
        Long codigoItem,
        Long codigoEmprestimo,
        Long livroId,
        String livroTitulo,
        String livroAutor,
        Long usuarioId,
        String usuarioNome,
        String usuarioCpf,
        LocalDateTime dataEmprestimo,
        LocalDate dataDevolucaoPrevista,
        LocalDate dataDevolucaoReal,
        StatusItemEmprestimo status,
        boolean atrasado,
        long diasAtraso,
        BigDecimal multaGerada,
        boolean multaPaga,
        int renovacoes) {

    public static ItemEmprestimoResponse from(ItemEmprestimo i, LocalDate hoje) {
        Emprestimo e = i.getEmprestimo();
        boolean atrasado = i.isAtrasado(hoje);
        long diasAtraso = atrasado ? ChronoUnit.DAYS.between(i.getDataDevolucaoPrevista(), hoje) : 0;
        return new ItemEmprestimoResponse(
                i.getCodigoItemEmprestimo(),
                e.getCodigoEmprestimo(),
                i.getLivro().getCodigo(),
                i.getLivro().getTitulo(),
                i.getLivro().getAutor(),
                e.getUsuario().getCodigoUsuario(),
                e.getUsuario().getNome(),
                e.getUsuario().getCpf(),
                e.getDataEmprestimo(),
                i.getDataDevolucaoPrevista(),
                i.getDataDevolucaoReal(),
                i.getStatus(),
                atrasado,
                diasAtraso,
                i.getMultaGerada(),
                i.isMultaPaga(),
                i.getRenovacoes());
    }
}
