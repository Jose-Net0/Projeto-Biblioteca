package org.iftm.modelo_api_rest.repositories;

import java.time.LocalDate;
import java.util.List;

import org.iftm.modelo_api_rest.entities.Bloqueio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BloqueioRepository extends JpaRepository<Bloqueio, Long> {

    String CONDICAO_VIGENTE = "b.revogado = false AND b.dataInicio <= :hoje AND (b.dataFim IS NULL OR b.dataFim >= :hoje)";

    @Query("SELECT COUNT(b) > 0 FROM Bloqueio b WHERE b.usuario.codigoUsuario = :usuarioId AND " + CONDICAO_VIGENTE)
    boolean existeBloqueioVigente(@Param("usuarioId") Long usuarioId, @Param("hoje") LocalDate hoje);

    @Query("SELECT COUNT(b) FROM Bloqueio b WHERE " + CONDICAO_VIGENTE)
    long contarVigentes(@Param("hoje") LocalDate hoje);

    @Query("SELECT b FROM Bloqueio b JOIN FETCH b.usuario WHERE " + CONDICAO_VIGENTE + " ORDER BY b.dataInicio DESC")
    List<Bloqueio> listarVigentes(@Param("hoje") LocalDate hoje);

    @Query("SELECT b FROM Bloqueio b JOIN FETCH b.usuario ORDER BY b.dataInicio DESC")
    List<Bloqueio> listarTodos();
}
