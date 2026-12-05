package org.iftm.modelo_api_rest.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.iftm.modelo_api_rest.dto.PageResponse;
import org.iftm.modelo_api_rest.dto.UsuarioRequest;
import org.iftm.modelo_api_rest.dto.UsuarioResponse;
import org.iftm.modelo_api_rest.dto.UsuarioSituacaoResponse;
import org.iftm.modelo_api_rest.entities.RegraEmprestimo;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.entities.enums.StatusItemEmprestimo;
import org.iftm.modelo_api_rest.entities.enums.StatusUsuario;
import org.iftm.modelo_api_rest.entities.enums.TipoUsuario;
import org.iftm.modelo_api_rest.exceptions.RecursoNaoEncontradoException;
import org.iftm.modelo_api_rest.exceptions.RegraNegocioException;
import org.iftm.modelo_api_rest.repositories.BloqueioRepository;
import org.iftm.modelo_api_rest.repositories.EmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.ItemEmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.RegraEmprestimoRepository;
import org.iftm.modelo_api_rest.repositories.UsuarioRepository;
import org.iftm.modelo_api_rest.security.UsuarioAutenticado;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private static final String SENHA_PADRAO_LEITOR = "aluno123";

    private final UsuarioRepository usuarioRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final ItemEmprestimoRepository itemRepository;
    private final BloqueioRepository bloqueioRepository;
    private final RegraEmprestimoRepository regraRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioAutenticado autenticado;
    private final Clock clock;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          EmprestimoRepository emprestimoRepository,
                          ItemEmprestimoRepository itemRepository,
                          BloqueioRepository bloqueioRepository,
                          RegraEmprestimoRepository regraRepository,
                          PasswordEncoder passwordEncoder,
                          UsuarioAutenticado autenticado,
                          Clock clock) {
        this.usuarioRepository = usuarioRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.itemRepository = itemRepository;
        this.bloqueioRepository = bloqueioRepository;
        this.regraRepository = regraRepository;
        this.passwordEncoder = passwordEncoder;
        this.autenticado = autenticado;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public PageResponse<UsuarioResponse> buscar(String busca, TipoUsuario tipo, StatusUsuario status, Pageable pageable) {
        return PageResponse.of(usuarioRepository.buscar(Filtros.like(busca), tipo, status, pageable),
                UsuarioResponse::from);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.from(obter(id));
    }

    @Transactional(readOnly = true)
    public UsuarioSituacaoResponse situacao(Long id) {
        Usuario u = obter(id);
        LocalDate hoje = LocalDate.now(clock);

        long ativos = itemRepository.contarPorUsuarioEStatus(id, StatusItemEmprestimo.EMPRESTADO);
        long atrasados = itemRepository.contarAtrasadosPorUsuario(id, hoje);
        BigDecimal multas = itemRepository.somarMultasPendentesPorUsuario(id);
        boolean bloqueado = bloqueioRepository.existeBloqueioVigente(id, hoje);
        Optional<RegraEmprestimo> regraOpt = regraRepository.findByTipoUsuarioAndAtivaTrue(u.getTipoUsuario());

        List<String> impedimentos = new ArrayList<>();
        if (!u.isAtivo()) {
            impedimentos.add("Cadastro inativo.");
        }
        if (bloqueado) {
            impedimentos.add("Aluno com bloqueio ativo. Empréstimo não permitido.");
        }
        if (atrasados > 0) {
            impedimentos.add("Aluno com empréstimo em atraso (" + atrasados + " item). Empréstimo não permitido.");
        }
        if (multas.signum() > 0) {
            impedimentos.add("Possui multa pendente de R$ " + multas + ".");
        }
        if (regraOpt.isEmpty()) {
            impedimentos.add("Sem regra de empréstimo ativa para o perfil " + u.getTipoUsuario() + ".");
        } else if (ativos >= regraOpt.get().getLimiteEmprestimos()) {
            impedimentos.add("Atingiu o limite de " + regraOpt.get().getLimiteEmprestimos() + " livros simultâneos.");
        }

        return new UsuarioSituacaoResponse(
                UsuarioResponse.from(u),
                impedimentos.isEmpty(),
                impedimentos,
                ativos,
                regraOpt.map(RegraEmprestimo::getLimiteEmprestimos).orElse(null),
                regraOpt.map(RegraEmprestimo::getPrazoDias).orElse(null),
                atrasados,
                multas,
                bloqueado);
    }

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest req) {
        exigirAdminSeFuncionario(req.tipoUsuario());
        String cpf = formatarCpf(req.cpf());
        String email = req.email().trim().toLowerCase();
        if (usuarioRepository.existsByCpf(cpf)) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este CPF.");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
        }
        Usuario u = new Usuario();
        preencherDadosBasicos(u, req, cpf, email);
        aplicarCredenciais(u, req, true);
        return UsuarioResponse.from(usuarioRepository.save(u));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest req) {
        Usuario u = obter(id);
        if (u.getTipoUsuario().isFuncionario() || req.tipoUsuario().isFuncionario()) {
            exigirAdminSeFuncionario(TipoUsuario.ADMIN);
        }
        String cpf = formatarCpf(req.cpf());
        String email = req.email().trim().toLowerCase();
        if (usuarioRepository.existsByCpfAndCodigoUsuarioNot(cpf, id)) {
            throw new RegraNegocioException("Já existe outro usuário cadastrado com este CPF.");
        }
        if (usuarioRepository.existsByEmailIgnoreCaseAndCodigoUsuarioNot(email, id)) {
            throw new RegraNegocioException("Já existe outro usuário cadastrado com este e-mail.");
        }
        preencherDadosBasicos(u, req, cpf, email);
        aplicarCredenciais(u, req, false);
        return UsuarioResponse.from(u);
    }

    /**
     * UC006 — Exclusão/Inativação de Usuário (RN01):
     * impede se houver empréstimos ativos ou multas pendentes;
     * se já possuir histórico encerrado, inativa o cadastro para preservar a auditoria.
     */
    @Transactional
    public void excluir(Long id) {
        Usuario u = obter(id);
        if (u.getTipoUsuario().isFuncionario()) {
            exigirAdminSeFuncionario(TipoUsuario.ADMIN);
        }
        long ativos = itemRepository.contarPorUsuarioEStatus(id, StatusItemEmprestimo.EMPRESTADO);
        BigDecimal multas = itemRepository.somarMultasPendentesPorUsuario(id);
        if (ativos > 0 || multas.signum() > 0) {
            throw new RegraNegocioException(
                    "Não é permitido excluir/inativar usuário com empréstimos ativos ou multas pendentes.");
        }
        if (emprestimoRepository.existsByUsuarioCodigoUsuario(id) || !u.getBloqueios().isEmpty()) {
            u.setStatus(StatusUsuario.INATIVO);
            return;
        }
        usuarioRepository.delete(u);
    }

    Usuario obter(Long id) {
        return usuarioRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }

    private void exigirAdminSeFuncionario(TipoUsuario tipo) {
        if (tipo.isFuncionario() && !autenticado.isAdmin()) {
            throw new AccessDeniedException("Apenas administradores podem gerenciar funcionários.");
        }
    }

    private void preencherDadosBasicos(Usuario u, UsuarioRequest req, String cpfFormatado, String email) {
        u.setNome(req.nome().trim());
        u.setCpf(cpfFormatado);
        u.setMatricula(Filtros.vazioParaNulo(req.matricula()));
        u.setEmail(email);
        u.setTipoUsuario(req.tipoUsuario());
        u.setTelefone(Filtros.vazioParaNulo(req.telefone()));
        u.setEndereco(Filtros.vazioParaNulo(req.endereco()));
        u.setStatus(req.status() != null ? req.status() : StatusUsuario.ATIVO);
    }

    private void aplicarCredenciais(Usuario u, UsuarioRequest req, boolean novoCadastro) {
        String login = Filtros.vazioParaNulo(req.login());
        if (req.tipoUsuario().isFuncionario() && login == null) {
            login = u.getEmail();
        }
        if (login != null) {
            boolean loginDuplicado = novoCadastro
                    ? usuarioRepository.existsByLogin(login)
                    : usuarioRepository.existsByLoginAndCodigoUsuarioNot(login, u.getCodigoUsuario());
            if (loginDuplicado) {
                throw new RegraNegocioException("Este login já está em uso.");
            }
        }
        u.setLogin(login);

        String senha = Filtros.vazioParaNulo(req.senha());
        if (novoCadastro && senha == null) {
            if (req.tipoUsuario().isFuncionario()) {
                throw new RegraNegocioException("Informe uma senha inicial para o funcionário.");
            }
            senha = SENHA_PADRAO_LEITOR;
        }
        if (senha != null) {
            u.setSenha(passwordEncoder.encode(senha));
        }
    }

    static String formatarCpf(String cpf) {
        String digitos = cpf.replaceAll("\\D", "");
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-" + digitos.substring(9);
    }
}
