package org.iftm.modelo_api_rest.repositories;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.entities.enums.StatusUsuario;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);

    @Query("SELECT u FROM Usuario u WHERE LOWER(u.login) = LOWER(:identificador) OR LOWER(u.email) = LOWER(:identificador)")
    Optional<Usuario> buscarPorLoginOuEmail(@Param("identificador") String identificador);

    boolean existsByCpf(String cpf);

    boolean existsByCpfAndCodigoUsuarioNot(String cpf, Long codigoUsuario);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndCodigoUsuarioNot(String email, Long codigoUsuario);

    boolean existsByLogin(String login);

    boolean existsByLoginAndCodigoUsuarioNot(String login, Long codigoUsuario);

    long countByStatusAndTipoUsuarioIn(StatusUsuario status, Collection<TipoUsuario> tipos);

    /**
     * Busca paginada com filtros opcionais.
     * {@code busca} deve chegar em minúsculas e já envolvida por '%' (ou nula).
     */
    @Query("""
            SELECT u FROM Usuario u
            WHERE (:busca IS NULL
                   OR LOWER(u.nome) LIKE :busca
                   OR u.cpf LIKE :busca
                   OR LOWER(u.matricula) LIKE :busca
                   OR LOWER(u.email) LIKE :busca)
              AND (:tipo IS NULL OR u.tipoUsuario = :tipo)
              AND (:status IS NULL OR u.status = :status)
            """)
    Page<Usuario> buscar(@Param("busca") String busca,
                         @Param("tipo") TipoUsuario tipo,
                         @Param("status") StatusUsuario status,
                         Pageable pageable);

    /** UC008 RN03: lista usuários não bloqueados para relatórios gerenciais. */
    @Query("""
            SELECT u FROM Usuario u
            WHERE NOT EXISTS (
                SELECT 1 FROM Bloqueio b
                WHERE b.usuario = u AND b.revogado = false
                  AND b.dataInicio <= :hoje AND (b.dataFim IS NULL OR b.dataFim >= :hoje)
            )
            ORDER BY u.nome ASC
            """)
    List<Usuario> listarSemBloqueioVigente(@Param("hoje") java.time.LocalDate hoje);
}
