package org.iftm.modelo_api_rest.security;

import java.time.Clock;
import java.time.LocalDateTime;

import org.iftm.modelo_api_rest.dto.AuthDtos.LoginRequest;
import org.iftm.modelo_api_rest.dto.AuthDtos.TokenResponse;
import org.iftm.modelo_api_rest.dto.AuthDtos.UsuarioLogado;
import org.iftm.modelo_api_rest.entities.Usuario;
import org.iftm.modelo_api_rest.exceptions.AutenticacaoException;
import org.iftm.modelo_api_rest.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * UC001 — Autenticar-se:
 * aceita login por e-mail (RNF01) ou identificador de usuário, valida senha criptografada (RN02)
 * e bloqueia o acesso por {@code minutosBloqueio} após {@value Usuario#MAX_TENTATIVAS_LOGIN}
 * tentativas incorretas consecutivas (RN03).
 */
@Service
public class AuthService {

    private static final String CREDENCIAIS_INVALIDAS = "Login ou senha incorretos.";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final Clock clock;
    private final int minutosBloqueio;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
                       TokenService tokenService, Clock clock,
                       @Value("${app.login.minutos-bloqueio:5}") int minutosBloqueio) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.clock = clock;
        this.minutosBloqueio = minutosBloqueio;
    }

    @Transactional(noRollbackFor = AutenticacaoException.class)
    public TokenResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.buscarPorLoginOuEmail(request.login().trim())
                .orElseThrow(() -> new AutenticacaoException(CREDENCIAIS_INVALIDAS));

        LocalDateTime agora = LocalDateTime.now(clock);
        if (usuario.isContaTravada(agora)) {
            throw new AutenticacaoException(
                    "Acesso temporariamente bloqueado por 5 minutos após 3 tentativas incorretas.");
        }
        if (usuario.getSenha() == null || !passwordEncoder.matches(request.senha(), usuario.getSenha())) {
            usuario.registrarFalhaLogin(agora, minutosBloqueio);
            throw new AutenticacaoException(CREDENCIAIS_INVALIDAS);
        }
        if (!usuario.isAtivo()) {
            throw new AutenticacaoException("Usuário inativo. Procure a administração da biblioteca.");
        }

        usuario.registrarLoginComSucesso();
        TokenService.TokenGerado token = tokenService.gerar(usuario);
        return new TokenResponse(token.token(), "Bearer", token.expiraEm(), toUsuarioLogado(usuario));
    }

    @Transactional(readOnly = true)
    public UsuarioLogado usuarioAtual(Long uid) {
        return usuarioRepository.findById(uid)
                .map(this::toUsuarioLogado)
                .orElseThrow(() -> new AutenticacaoException("Sessão inválida."));
    }

    private UsuarioLogado toUsuarioLogado(Usuario u) {
        String loginExibicao = u.getLogin() != null ? u.getLogin() : u.getEmail();
        return new UsuarioLogado(u.getCodigoUsuario(), u.getNome(), loginExibicao, u.getTipoUsuario());
    }
}
