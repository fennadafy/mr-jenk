package com.buy01.api_gateway.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class GatewaySecurityHandlersTest {
    // A fresh in-memory WebFlux exchange captures the headers and JSON for each request.
    private final MockServerWebExchange exchange = MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/users/me"));

    // The real entry point translates authentication failures into HTTP responses.
    private final RestAuthenticationEntryPoint entryPoint = new RestAuthenticationEntryPoint();

    // Verify that the HTTP status, challenge and public JSON error agree.
    private void assertError(HttpStatus status, String message) {
        var response = exchange.getResponse();
        assertEquals(status, response.getStatusCode());
        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
        if (status == HttpStatus.UNAUTHORIZED) {
            assertEquals("Bearer", response.getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
        }
        var body = new ObjectMapper().readTree(response.getBodyAsString().block());
        assertEquals(status.value(), body.get("status").asInt());
        assertEquals(message, body.get("message").asString());
        assertEquals("/api/users/me", body.get("path").asString());
    }

    // Missing credentials should prompt the caller for a bearer token.
    @Test
    void requestsAuthenticationWhenCredentialsAreMissing() {
        entryPoint.commence(exchange, new InsufficientAuthenticationException("Missing credentials")).block();
        assertError(HttpStatus.UNAUTHORIZED, "Authentication required");
    }

    // An expired token should tell the caller why authentication failed.
    @Test
    void reportsExpiredToken() {
        var error = new OAuth2Error("invalid_token", "JWT expired yesterday", null);
        entryPoint.commence(exchange, new OAuth2AuthenticationException(error)).block();
        assertError(HttpStatus.UNAUTHORIZED, "Token expired");
    }

    // Other token errors should hide internal validation details.
    @Test
    void hidesInvalidTokenDetails() {
        var error = new OAuth2Error("invalid_token", "Signature validation failed", null);
        entryPoint.commence(exchange, new OAuth2AuthenticationException(error)).block();
        assertError(HttpStatus.UNAUTHORIZED, "Invalid token");
    }

    // An authenticated caller without permission should receive 403 without a new challenge.
    @Test
    void deniesAccessWithoutRequestingNewCredentials() {
        new RestAccessDeniedHandler().handle(exchange, new AccessDeniedException("Missing role")).block();
        assertError(HttpStatus.FORBIDDEN, "Access denied");
        assertNull(exchange.getResponse().getHeaders().getFirst(HttpHeaders.WWW_AUTHENTICATE));
    }
}
