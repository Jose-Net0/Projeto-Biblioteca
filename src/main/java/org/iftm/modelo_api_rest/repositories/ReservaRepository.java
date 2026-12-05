package org.iftm.modelo_api_rest.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.iftm.modelo_api_rest.entities.Reserva;
import org.iftm.modelo_api_rest.entities.enums.StatusReserva;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    long countByStatus(StatusReserva status);

    long countByLivroCodigoAndStatus(Long livroId, StatusReserva status);

    long countByUsuarioCodigoUsuarioAndStatus(Long usuarioId, StatusReserva status);

    long countByLivroCodigoAndStatusAndUsuarioCodigoUsuarioNot(Long livroId, StatusReserva status, Long usuarioId);

    @Query("""
            SELECT COUNT(r) + 1 FROM Reserva r
            WHERE r.livro.codigo = :livroId
              AND r.status = org.iftm.modelo_api_rest.entities.enums.StatusReserva.ATIVA
              AND r.codigoReserva < :codigoReserva
            """)
    int calcularPosicaoNaFila(@Param("livroId") Long livroId, @Param("codigoReserva") Long codigoReserva);

    boolean existsByLivroCodigoAndUsuarioCodigoUsuarioAndStatus(Long livroId, Long usuarioId, StatusReserva status);

    Optional<Reserva> findFirstByLivroCodigoAndUsuarioCodigoUsuarioAndStatus(Long livroId, Long usuarioId, StatusReserva status);

    @Query("SELECT r FROM Reserva r JOIN FETCH r.livro JOIN FETCH r.usuario u WHERE u.codigoUsuario = :usuarioId ORDER BY r.dataReserva DESC")
    List<Reserva> listarPorUsuario(@Param("usuarioId") Long usuarioId);

    @Query(value = """
            SELECT r FROM Reserva r JOIN FETCH r.usuario u JOIN FETCH r.livro l
            WHERE (:status IS NULL OR r.status = :status)
              AND (:busca IS NULL OR LOWER(u.nome) LIKE :busca OR LOWER(l.titulo) LIKE :busca)
            """,
            countQuery = """
            SELECT COUNT(r) FROM Reserva r JOIN r.usuario u JOIN r.livro l
            WHERE (:status IS NULL OR r.status = :status)
              AND (:busca IS NULL OR LOWER(u.nome) LIKE :busca OR LOWER(l.titulo) LIKE :busca)
            """)
    Page<Reserva> buscar(@Param("status") StatusReserva status,
                         @Param("busca") String busca,
                         Pageable pageable);
}
