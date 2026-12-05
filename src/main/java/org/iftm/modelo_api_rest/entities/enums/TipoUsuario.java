package org.iftm.modelo_api_rest.entities.enums;

/**
 * Perfis de usuário do sistema.
 * <p>
 * Leitores (ALUNO, PROFESSOR, COORDENADOR) apenas tomam livros emprestados.
 * Funcionários (BIBLIOTECARIO, ADMIN) também podem acessar o painel administrativo.
 */
public enum TipoUsuario {
    ALUNO,
    PROFESSOR,
    COORDENADOR,
    BIBLIOTECARIO,
    ADMIN;

    public boolean isFuncionario() {
        return this == BIBLIOTECARIO || this == ADMIN;
    }
}
