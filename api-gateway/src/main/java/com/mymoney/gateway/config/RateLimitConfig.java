package com.mymoney.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.beans.factory.annotation.Autowired;
import com.mymoney.gateway.util.JwtProvider;
import com.nimbusds.jwt.SignedJWT;
import reactor.core.publisher.Mono;
import java.util.Objects;

@Configuration
public class RateLimitConfig {

    @Autowired
    private JwtProvider jwtProvider;

    @Primary
    @Bean
    public KeyResolver ipKeyResolver() {
        return exchange -> Mono
                .just(Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getAddress().getHostAddress());
    }

    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                try {
                    SignedJWT signedJWT = jwtProvider.verifyToken(token);
                    return Mono.just(signedJWT.getJWTClaimsSet().getSubject());
                } catch (Exception e) {
                    // Fallback to IP if token parsing fails
                    return Mono.just(Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getAddress()
                            .getHostAddress());
                }
            }
            // Fallback to IP for unauthenticated requests
            return Mono.just(
                    Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getAddress().getHostAddress());
        };
    }
}
