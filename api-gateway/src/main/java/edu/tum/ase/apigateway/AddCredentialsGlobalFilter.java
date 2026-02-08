package edu.tum.ase.apigateway;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AddCredentialsGlobalFilter implements GlobalFilter  {
    private static final String USERNAME_HEADER = "current-user";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return exchange.<Authentication>getPrincipal().flatMap(p -> {
            final ServerHttpRequest request = exchange.getRequest().mutate().header(USERNAME_HEADER, p.getName()).build();

            return chain.filter(exchange.mutate().request(request).build());
        });
    }
}