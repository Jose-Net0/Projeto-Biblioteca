package org.iftm.modelo_api_rest.repositories;

import org.iftm.modelo_api_rest.entities.Emprestimo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    boolean existsByUsuarioCodigoUsuario(Long codigoUsuario);

    /** {@code busca} (nome/CPF do leitor) deve chegar em minúsculas e envolvida por '%' (ou nula). */
    @Query(value = """
            SELECT e FROM Emprestimo e JOIN FETCH e.usuario u
            WHERE (:usuarioId IS NULL OR u.codigoUsuario = :usuarioId)
              AND (:busca IS NULL OR LOWER(u.nome) LIKE :busca OR u.cpf LIKE :busca)
            """,
            countQuery = """
            SELECT COUNT(e) FROM Emprestimo e JOIN e.usuario u
            WHERE (:usuarioId IS NULL OR u.codigoUsuario = :usuarioId)
              AND (:busca IS NULL OR LOWER(u.nome) LIKE :busca OR u.cpf LIKE :busca)
            """)
    Page<Emprestimo> buscar(@Param("usuarioId") Long usuarioId,
                            @Param("busca") String busca,
                            Pageable pageable);
}
