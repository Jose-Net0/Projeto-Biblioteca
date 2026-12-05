package org.iftm.modelo_api_rest.repositories;

import java.util.List;
import java.util.Optional;

import org.iftm.modelo_api_rest.entities.RegraEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegraEmprestimoRepository extends JpaRepository<RegraEmprestimo, Long> {

    Optional<RegraEmprestimo> findByTipoUsuarioAndAtivaTrue(TipoUsuario tipoUsuario);

    List<RegraEmprestimo> findAllByOrderByCodigoRegraEmprestimoAsc();
}
