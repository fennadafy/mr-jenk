package com.buy01.api_gateway.security;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.buy01.api_gateway.dto.ApiError;

import reactor.core.publisher.Mono;

@Component
public class RestAuthenticationEntryPoint implements ServerAuthenticationEntryPoint {

    @Override
    public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException ex) {
        String message = "Authentication required";
        if (ex instanceof OAuth2AuthenticationException oae) {
            String desc = oae.getError().getDescription();
            message = (desc != null && desc.contains("expired"))
                    ? "Token expired"
                    : "Invalid token";
        }
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        return ApiError.write(exchange, HttpStatus.UNAUTHORIZED, message);
    }
}
