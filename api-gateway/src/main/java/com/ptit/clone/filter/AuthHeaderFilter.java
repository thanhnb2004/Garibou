package com.ptit.clone.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * Reads userId/username/role from the reactive WebSession (shared with user-service/driver-service via Redis)
 * and injects X-User-Id, X-Username, X-User-Role headers for downstream services.
 * Inbound copies of those headers are stripped to prevent spoofing.
 */
@Component
public class AuthHeaderFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(AuthHeaderFilter.class);

    private static final List<String> PUBLIC_PATTERNS = List.of(
            "/api/auth/**",
            "/actuator/**"
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        ServerHttpRequest stripped = exchange.getRequest().mutate()
                .headers(h -> {
                    h.remove("X-User-Id");
                    h.remove("X-User-Role");
                    h.remove("X-Username");
                })
                .build();

        if (isPublic(path)) {
            return chain.filter(exchange.mutate().request(stripped).build());
        }

        return exchange.getSession().flatMap(session -> {
            Object userId = session.getAttribute("userId");
            Object username = session.getAttribute("username");
            Object role = session.getAttribute("role");

            if (userId == null) {
                log.debug("Unauthenticated request to {}", path);
                exchange.getResponse().setRawStatusCode(401);
                return exchange.getResponse().setComplete();
            }

            ServerHttpRequest mutated = stripped.mutate()
                    .header("X-User-Id", String.valueOf(userId))
                    .header("X-Username", String.valueOf(username))
                    .header("X-User-Role", String.valueOf(role))
                    .build();

            return chain.filter(exchange.mutate().request(mutated).build());
        });
    }

    private boolean isPublic(String path) {
        return PUBLIC_PATTERNS.stream().anyMatch(p -> pathMatcher.match(p, path));
    }

    @Override
    public int getOrder() {
        return -100;
    }

}
