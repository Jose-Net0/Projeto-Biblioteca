package org.iftm.modelo_api_rest.repositories;

import java.util.List;

import org.iftm.modelo_api_rest.entities.Livro;
import org.iftm.modelo_api_rest.entities.enums.StatusLivro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LivroRepository extends JpaRepository<Livro, Long> {

    boolean existsByTituloIgnoreCase(String titulo);

    boolean existsByTituloIgnoreCaseAndCodigoNot(String titulo, Long codigo);

    /** {@code busca} deve chegar em minúsculas e já envolvida por '%' (ou nula). */
    @Query("""
            SELECT l FROM Livro l
            WHERE (:busca IS NULL
                   OR LOWER(l.titulo) LIKE :busca
                   OR LOWER(l.autor) LIKE :busca
                   OR LOWER(l.isbn) LIKE :busca)
              AND (:categoria IS NULL OR l.categoria = :categoria)
              AND (:status IS NULL OR l.status = :status)
            """)
    Page<Livro> buscar(@Param("busca") String busca,
                       @Param("categoria") String categoria,
                       @Param("status") StatusLivro status,
                       Pageable pageable);

    @Query("SELECT DISTINCT l.categoria FROM Livro l WHERE l.categoria IS NOT NULL ORDER BY l.categoria")
    List<String> listarCategorias();

    @Query("SELECT COALESCE(SUM(l.quantidadeExemplares), 0) FROM Livro l")
    long somarExemplares();

    @Query("SELECT COALESCE(SUM(l.exemplaresDisponiveis), 0) FROM Livro l WHERE l.status <> org.iftm.modelo_api_rest.entities.enums.StatusLivro.EM_MANUTENCAO")
    long somarExemplaresDisponiveis();
}
