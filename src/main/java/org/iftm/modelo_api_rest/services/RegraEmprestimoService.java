package org.iftm.modelo_api_rest.services;

import java.util.List;

import org.iftm.modelo_api_rest.dto.RegraEmprestimoDtos.RegraEmprestimoRequest;
import org.iftm.modelo_api_rest.dto.RegraEmprestimoDtos.RegraEmprestimoResponse;
import org.iftm.modelo_api_rest.entities.RegraEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;
import org.iftm.modelo_api_rest.exceptions.RecursoNaoEncontradoException;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;
import org.iftm.modelo_api_rest.repositories.RegraEmprestimoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegraEmprestimoService {

    private final RegraEmprestimoRepository repository;

    public RegraEmprestimoService(RegraEmprestimoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<RegraEmprestimoResponse> listar() {
        return repository.findAllByOrderByCodigoRegraEmprestimoAsc().stream()
                .map(RegraEmprestimoResponse::from)
                .toList();
    }

    @Transactional
    public RegraEmprestimoResponse atualizar(Long id, RegraEmprestimoRequest req) {
        RegraEmprestimo regra = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Regra de empréstimo", id));
        if (req.multaMax().compareTo(req.multaPorDia()) < 0) {
            throw new RegraNegocioException("A multa máxima não pode ser menor que a multa diária.");
        }
        regra.setPrazoDias(req.prazoDias());
        regra.setMultaPorDia(req.multaPorDia());
        regra.setMultaMax(req.multaMax());
        regra.setLimiteEmprestimos(req.limiteEmprestimos());
        regra.setLimiteRenovacoes(req.limiteRenovacoes());
        regra.setAtiva(req.ativa());
        return RegraEmprestimoResponse.from(regra);
    }

    /** Regra vigente para o tipo de usuário; sem ela o usuário não pode tomar livros emprestados. */
    @Transactional(readOnly = true)
    public RegraEmprestimo regraAtiva(TipoUsuario tipo) {
        return repository.findByTipoUsuarioAndAtivaTrue(tipo)
                .orElseThrow(() -> new RegraNegocioException(
                        "Não há regra de empréstimo ativa para o perfil " + tipo + "."));
    }
}
