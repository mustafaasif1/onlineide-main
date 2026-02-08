package edu.tum.ase.apigateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.authentication.RedirectServerAuthenticationSuccessHandler;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;
import org.springframework.security.web.server.util.matcher.PathPatternParserServerWebExchangeMatcher;
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers;
import org.springframework.web.server.WebSession;

import java.net.URI;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        return http.authorizeExchange(ex -> {
                    ex.pathMatchers("/api/**").authenticated();
                    ex.anyExchange().permitAll();
                }).logout(logout -> {
                    logout.logoutUrl("/logout");
                    logout.logoutSuccessHandler((exchange, authentication) -> {
                        ServerHttpResponse response = exchange.getExchange().getResponse();
                        response.setStatusCode(HttpStatus.FOUND);
                        response.getHeaders().setLocation(URI.create("http://localhost:8082"));
                        response.getCookies().remove("JSESSIONID");
                        return response.setComplete();
                    });
                }).oauth2Login(Customizer.withDefaults()).oauth2Client(Customizer.withDefaults())
                .csrf(csrf -> csrf
                        .requireCsrfProtectionMatcher(exchange -> ServerWebExchangeMatchers.pathMatchers("/eureka/**").matches(exchange))
                        .csrfTokenRepository(new CookieServerCsrfTokenRepository())
                ).build();
    }
}

