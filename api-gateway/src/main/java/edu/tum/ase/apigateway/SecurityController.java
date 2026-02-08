package edu.tum.ase.apigateway;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
public class SecurityController {
    private static final String ANON_ROLE = "ROLE_ANONYMOUS";

    @RequestMapping("/api/authenticated")
    public Mono<Boolean> authenticated() {
        final Mono<SecurityContext> context = ReactiveSecurityContextHolder.getContext();
        return context.map(SecurityContext::getAuthentication).map(a -> a != null && a.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .noneMatch(ANON_ROLE::equals));
    }
}
