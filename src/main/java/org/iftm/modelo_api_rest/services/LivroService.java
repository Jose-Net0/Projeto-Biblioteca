package org.iftm.modelo_api_rest.services;

import java.util.List;

import org.iftm.modelo_api_rest.dto.LivroRequest;
import org.iftm.modelo_api_rest.dto.LivroResponse;
import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.entities.Livro;
import org.iftm.modelo_api_rest.entities.enums.StatusLivro;
import org.iftm.modelo_api_rest.exceptions.RecursoNaoEncontradoException;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.LivroRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LivroService {

    private final LivroRepository livroRepository;
    private final ItemEmprestimoRepository itemRepository;

    public LivroService(LivroRepository livroRepository, ItemEmprestimoRepository itemRepository) {
        this.livroRepository = livroRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<LivroResponse> buscar(String busca, String categoria, StatusLivro status, Pageable pageable) {
        return PageResponse.of(
                livroRepository.buscar(Filtros.like(busca), Filtros.vazioParaNulo(categoria), status, pageable),
                LivroResponse::from);
    }

    @Transactional(readOnly = true)
    public LivroResponse buscarPorId(Long id) {
        return LivroResponse.from(obter(id));
    }

    @Transactional(readOnly = true)
    public List<String> categorias() {
        return livroRepository.listarCategorias();
    }

    @Transactional
    public LivroResponse cadastrar(LivroRequest req) {
        String titulo = req.titulo().trim();
        if (livroRepository.existsByTituloIgnoreCase(titulo)) {
            throw new RegraNegocioException("Já existe um livro cadastrado com o título \"" + titulo + "\".");
        }
        Livro livro = new Livro();
        preencher(livro, req);
        livro.alterarQuantidadeExemplares(req.quantidadeExemplares());
        livro.colocarEmManutencao(Boolean.TRUE.equals(req.emManutencao()));
        return LivroResponse.from(livroRepository.save(livro));
    }

    @Transactional
    public LivroResponse atualizar(Long id, LivroRequest req) {
        Livro livro = obter(id);
        String titulo = req.titulo().trim();
        if (livroRepository.existsByTituloIgnoreCaseAndCodigoNot(titulo, id)) {
            throw new RegraNegocioException("Já existe outro livro cadastrado com o título \"" + titulo + "\".");
        }
        preencher(livro, req);
        livro.alterarQuantidadeExemplares(req.quantidadeExemplares());
        livro.colocarEmManutencao(Boolean.TRUE.equals(req.emManutencao()));
        return LivroResponse.from(livro);
    }

    @Transactional
    public void excluir(Long id) {
        Livro livro = obter(id);
        if (livro.getExemplaresEmprestados() > 0) {
            throw new RegraNegocioException("Livros com empréstimos ativos não podem ser excluídos.");
        }
        if (itemRepository.existsByLivroCodigo(id)) {
            throw new RegraNegocioException(
                    "Este livro possui histórico de movimentações e não pode ser excluído. Marque-o em manutenção.");
        }
        livroRepository.delete(livro);
    }

    Livro obter(Long id) {
        return livroRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Livro", id));
    }

    private void preencher(Livro livro, LivroRequest req) {
        livro.setIsbn(Filtros.vazioParaNulo(req.isbn()));
        livro.setTitulo(req.titulo().trim());
        livro.setAutor(req.autor().trim());
        livro.setCategoria(Filtros.vazioParaNulo(req.categoria()));
        livro.setEditora(Filtros.vazioParaNulo(req.editora()));
        livro.setAnoPublicacao(req.anoPublicacao());
    }
}
