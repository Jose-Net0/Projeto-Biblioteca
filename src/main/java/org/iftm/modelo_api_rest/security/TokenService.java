package org.iftm.modelo_api_rest.security;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.iftm.modelo_api_rest.entities.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Emite tokens JWT assinados (HS256) para usuários autenticados (Aluno, Bibliotecário e Administrador). */
@Service
public class TokenService {

    public static final String CLAIM_UID = "uid";
    public static final String CLAIM_NOME = "nome";
    public static final String CLAIM_ROLES = "roles";
    private static final String ISSUER = "bibliotecar-iftm";

    private final JwtEncoder encoder;
    private final Clock clock;
    private final long expiracaoMinutos;

    public TokenService(JwtEncoder encoder, Clock clock,
                        @Value("${app.jwt.expiracao-minutos:480}") long expiracaoMinutos) {
        this.encoder = encoder;
        this.clock = clock;
        this.expiracaoMinutos = expiracaoMinutos;
    }

    public TokenGerado gerar(Usuario usuario) {
        Instant agora = clock.instant();
        Instant expiraEm = agora.plus(expiracaoMinutos, ChronoUnit.MINUTES);
        String subject = usuario.getEmail() != null ? usuario.getEmail() : usuario.getLogin();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .issuedAt(agora)
                .expiresAt(expiraEm)
                .subject(subject)
                .claim(CLAIM_UID, usuario.getCodigoUsuario())
                .claim(CLAIM_NOME, usuario.getNome())
                .claim(CLAIM_ROLES, List.of(usuario.getTipoUsuario().name()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new TokenGerado(token, expiraEm);
    }

    public record TokenGerado(String token, Instant expiraEm) {
    }
}
