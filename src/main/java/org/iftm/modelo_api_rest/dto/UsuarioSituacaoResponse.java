package org.iftm.modelo_api_rest.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumo da situação de um leitor: o que ele tem emprestado e se pode retirar novos livros.
 * Usado na tela de novo empréstimo para orientar o bibliotecário antes de confirmar.
 */
public record UsuarioSituacaoResponse(
        UsuarioResponse usuario,
        boolean apto,
        List<String> impedimentos,
        long emprestimosAtivos,
        Integer limiteEmprestimos,
        Integer prazoDias,
        long itensAtrasados,
        BigDecimal multasPendentes,
        boolean bloqueado) {
}
