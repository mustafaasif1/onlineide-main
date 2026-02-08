package edu.tum.ase.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.security.Principal;

@SpringBootApplication
@RestController
@EnableDiscoveryClient
public class SecurityApplication extends SpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecurityApplication.class, args);
    }

    @RequestMapping(value = "/user", produces = {MediaType.APPLICATION_JSON_VALUE})
    public Mono<Principal> getPrincipal() {
        return ReactiveSecurityContextHolder.getContext().map(SecurityContext::getAuthentication);
    }
}
