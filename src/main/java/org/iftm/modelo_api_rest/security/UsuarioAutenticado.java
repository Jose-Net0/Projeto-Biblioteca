package org.iftm.modelo_api_rest.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** Acesso conveniente aos dados do usuário autenticado (extraídos do JWT). */
@Component
public class UsuarioAutenticado {

    public Long id() {
        Jwt jwt = jwt();
        if (jwt == null) {
            return null;
        }
        Number uid = jwt.getClaim(TokenService.CLAIM_UID);
        return uid != null ? uid.longValue() : null;
    }

    public String nome() {
        Jwt jwt = jwt();
        if (jwt == null) {
            return "Sistema";
        }
        String nome = jwt.getClaimAsString(TokenService.CLAIM_NOME);
        return nome != null ? nome : jwt.getSubject();
    }

    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    private Jwt jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        return null;
    }
}
