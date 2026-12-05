package org.iftm.modelo_api_rest.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.iftm.modelo_api_rest.entities.Emprestimo;

public record EmprestimoResponse(
        Long codigoEmprestimo,
        LocalDateTime dataEmprestimo,
        LocalDate dataDevolucaoPrevista,
        Long usuarioId,
        String usuarioNome,
        String usuarioCpf,
        String bibliotecarioResponsavel,
        List<ItemEmprestimoResponse> itens) {

    public static EmprestimoResponse from(Emprestimo e, LocalDate hoje) {
        return new EmprestimoResponse(
                e.getCodigoEmprestimo(),
                e.getDataEmprestimo(),
                e.getDataDevolucaoPrevista(),
                e.getUsuario().getCodigoUsuario(),
                e.getUsuario().getNome(),
                e.getUsuario().getCpf(),
                e.getBibliotecarioResponsavel(),
                e.getItens().stream().map(i -> ItemEmprestimoResponse.from(i, hoje)).toList());
    }
}
