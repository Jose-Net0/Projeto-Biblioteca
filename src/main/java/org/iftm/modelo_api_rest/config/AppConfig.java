package org.iftm.modelo_api_rest.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class AppConfig {

    /**
     * Relógio injetável: os serviços nunca chamam LocalDate.now() diretamente,
     * o que permite fixar a data em testes.
     */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    OpenAPI openAPI() {
        String esquema = "bearer-jwt";
        return new OpenAPI()
                .info(new Info()
                        .title("Bibliotecar — Biblioteca Aurora do Saber (API)")
                        .version("1.0.0")
                        .description("""
                                API REST do sistema Bibliotecar (UC001 a UC010): acervo, usuários, empréstimos, \
                                devoluções, renovações, reservas, bloqueios, regras e relatórios PDF/Excel.

                                **Como testar:** execute `POST /api/auth/login` com `carla@iftm.edu.br` / `admin123`, \
                                copie o token e clique em **Authorize**."""))
                .components(new Components().addSecuritySchemes(esquema,
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(esquema));
    }
}
