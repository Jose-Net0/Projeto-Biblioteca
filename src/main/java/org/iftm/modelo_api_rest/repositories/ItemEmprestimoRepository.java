package org.iftm.modelo_api_rest.repositories;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.iftm.modelo_api_rest.entities.ItemEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemEmprestimoRepository extends JpaRepository<ItemEmprestimo, Long> {

    // ---------- Consultas de elegibilidade do usuário ----------

    @Query("SELECT COUNT(i) FROM ItemEmprestimo i WHERE i.emprestimo.usuario.codigoUsuario = :usuarioId AND i.status = :status")
    long contarPorUsuarioEStatus(@Param("usuarioId") Long usuarioId, @Param("status") StatusItemEmprestimo status);

    @Query("""
            SELECT COUNT(i) FROM ItemEmprestimo i
            WHERE i.emprestimo.usuario.codigoUsuario = :usuarioId
              AND i.status = org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo.EMPRESTADO
              AND i.dataDevolucaoPrevista < :hoje
            """)
    long contarAtrasadosPorUsuario(@Param("usuarioId") Long usuarioId, @Param("hoje") LocalDate hoje);

    @Query("""
            SELECT COALESCE(SUM(i.multaGerada), 0) FROM ItemEmprestimo i
            WHERE i.emprestimo.usuario.codigoUsuario = :usuarioId
              AND i.multaGerada > 0 AND i.multaPaga = false
            """)
    BigDecimal somarMultasPendentesPorUsuario(@Param("usuarioId") Long usuarioId);

    @Query("""
            SELECT COUNT(i) > 0 FROM ItemEmprestimo i
            WHERE i.emprestimo.usuario.codigoUsuario = :usuarioId
              AND i.livro.codigo = :livroId
              AND i.status = org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo.EMPRESTADO
            """)
    boolean usuarioEstaComLivro(@Param("usuarioId") Long usuarioId, @Param("livroId") Long livroId);

    boolean existsByLivroCodigo(Long livroId);

    // ---------- Indicadores do painel ----------

    long countByStatus(StatusItemEmprestimo status);

    @Query("""
            SELECT COUNT(i) FROM ItemEmprestimo i
            WHERE i.status = org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo.EMPRESTADO
              AND i.dataDevolucaoPrevista < :hoje
            """)
    long contarAtrasados(@Param("hoje") LocalDate hoje);

    @Query("SELECT COALESCE(SUM(i.multaGerada), 0) FROM ItemEmprestimo i WHERE i.multaGerada > 0 AND i.multaPaga = false")
    BigDecimal somarMultasPendentes();

    // ---------- Listagens ----------

    /**
     * Busca paginada de itens com filtros combináveis.
     * {@code busca} (nome/CPF do leitor ou título do livro) deve chegar em minúsculas e envolvida por '%'.
     */
    @Query(value = """
            SELECT i FROM ItemEmprestimo i
              JOIN FETCH i.livro l
              JOIN FETCH i.emprestimo e
              JOIN FETCH e.usuario u
            WHERE (:status IS NULL OR i.status = :status)
              AND (:apenasAtrasados = false OR (i.status = org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo.EMPRESTADO AND i.dataDevolucaoPrevista < :hoje))
              AND (:apenasMultas = false OR (i.multaGerada > 0 AND i.multaPaga = false))
              AND (:usuarioId IS NULL OR u.codigoUsuario = :usuarioId)
              AND (:busca IS NULL OR LOWER(u.nome) LIKE :busca OR u.cpf LIKE :busca OR LOWER(l.titulo) LIKE :busca)
            """,
            countQuery = """
            SELECT COUNT(i) FROM ItemEmprestimo i
              JOIN i.livro l
              JOIN i.emprestimo e
              JOIN e.usuario u
            WHERE (:status IS NULL OR i.status = :status)
              AND (:apenasAtrasados = false OR (i.status = org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo.EMPRESTADO AND i.dataDevolucaoPrevista < :hoje))
              AND (:apenasMultas = false OR (i.multaGerada > 0 AND i.multaPaga = false))
              AND (:usuarioId IS NULL OR u.codigoUsuario = :usuarioId)
              AND (:busca IS NULL OR LOWER(u.nome) LIKE :busca OR u.cpf LIKE :busca OR LOWER(l.titulo) LIKE :busca)
            """)
    Page<ItemEmprestimo> buscar(@Param("status") StatusItemEmprestimo status,
                                @Param("apenasAtrasados") boolean apenasAtrasados,
                                @Param("apenasMultas") boolean apenasMultas,
                                @Param("usuarioId") Long usuarioId,
                                @Param("busca") String busca,
                                @Param("hoje") LocalDate hoje,
                                Pageable pageable);

    @Query("""
            SELECT i FROM ItemEmprestimo i
              JOIN FETCH i.livro
              JOIN FETCH i.emprestimo e
              JOIN FETCH e.usuario
            WHERE i.status = org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo.EMPRESTADO
              AND i.dataDevolucaoPrevista < :hoje
            ORDER BY i.dataDevolucaoPrevista ASC
            """)
    List<ItemEmprestimo> listarAtrasados(@Param("hoje") LocalDate hoje, Pageable pageable);
}
