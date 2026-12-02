package com.filter;

import com.security.GatewayJwtTokenService;
import lombok.RequiredArgsConstructor;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;

import org.springframework.core.Ordered;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class JwtSlidingExpirationGlobalFilter
        implements GlobalFilter, Ordered {

    private final GatewayJwtTokenService jwtTokenService;

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain
    ) {

        return exchange.getPrincipal()
                .ofType(JwtAuthenticationToken.class)
                .map(authentication -> {

                    var jwt = authentication.getToken();

                    Long userId = Long.valueOf(
                            jwt.getSubject()
                    );

                    String role = jwt.getClaimAsString("role");

                    String newToken =
                            jwtTokenService.generateToken(userId, role);

                    // 新 Token 放入响应头
                    exchange.getResponse()
                            .getHeaders()
                            .set("X-Access-Token", newToken);

                    return true;
                })
                .defaultIfEmpty(false)
                .flatMap(ignored -> chain.filter(exchange));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}