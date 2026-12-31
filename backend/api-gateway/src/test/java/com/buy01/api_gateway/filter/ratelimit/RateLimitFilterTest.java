package com.buy01.api_gateway.filter.ratelimit;

import java.net.InetSocketAddress;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RateLimitFilterTest {
    // Requests from this client share a quota for each matching rule.
    private static final String CLIENT = "192.0.2.1";

    // The login route allows five requests per minute for each client.
    private static final String LOGIN = "/api/auth/login";

    // Use the real route patterns and a fresh set of token buckets for each test.
    private final RateLimitFilter filter = new RateLimitFilter(new RateLimitConfig());

    // Mockito records forwarded requests without contacting a downstream service.
    private final GatewayFilterChain chain = mock(GatewayFilterChain.class);

    // Run the reactive filter to completion and return the exchange for response checks.
    private MockServerWebExchange send(HttpMethod method, String path, String ip) {
        var request = MockServerHttpRequest.method(method, path)
                .remoteAddress(new InetSocketAddress(ip, 1234)).build();
        var exchange = MockServerWebExchange.from(request);
        when(chain.filter(exchange)).thenReturn(Mono.empty());
        filter.filter(exchange, chain).block();
        return exchange;
    }

    // Check that every request within the quota reaches the downstream service.
    private void useQuota(String path, int count) {
        for (int i = 0; i < count; i++) {
            var exchange = send(HttpMethod.POST, path, CLIENT);
            verify(chain).filter(exchange);
        }
    }

    // The sixth login attempt should receive a JSON error and a retry delay.
    @Test
    void blocksSixthLoginWithRetryHeader() {
        useQuota(LOGIN, 5);
        var blocked = send(HttpMethod.POST, LOGIN, CLIENT);

        verify(chain, never()).filter(blocked);
        var response = blocked.getResponse();
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());
        assertTrue(Long.parseLong(response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER)) > 0);
        var body = new ObjectMapper().readTree(response.getBodyAsString().block());
        assertEquals(429, body.get("status").asInt());
        assertEquals(LOGIN, body.get("path").asString());
    }

    // Exhausting one client's login quota must leave another client's quota available.
    @Test
    void separatesClientsByIpAddress() {
        useQuota(LOGIN, 5);
        var other = send(HttpMethod.POST, LOGIN, "192.0.2.2");
        verify(chain).filter(other);
    }

    // A CORS preflight must still pass when normal login requests are blocked.
    @Test
    void allowsPreflightAfterLoginQuotaIsUsed() {
        useQuota(LOGIN, 5);
        var preflight = send(HttpMethod.OPTIONS, LOGIN, CLIENT);
        verify(chain).filter(preflight);
    }

    // Signup has ten independent attempts even after five login requests.
    @Test
    void keepsSignupQuotaSeparateFromLogin() {
        useQuota(LOGIN, 5);
        String signup = "/api/auth/signup";
        useQuota(signup, 10);
        var blocked = send(HttpMethod.POST, signup, CLIENT);
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, blocked.getResponse().getStatusCode());
        verify(chain, never()).filter(blocked);
    }

    // The specific avatar rule takes priority over the broader users rule.
    @Test
    void appliesStricterLimitToAvatarUploads() {
        String avatar = "/api/users/me/avatar";
        useQuota(avatar, 5);
        var blocked = send(HttpMethod.POST, avatar, CLIENT);
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, blocked.getResponse().getStatusCode());
        verify(chain, never()).filter(blocked);
    }

    // A public product request should still pass after the login quota runs out.
    @Test
    void forwardsUnmatchedProductRoute() {
        useQuota(LOGIN, 5);
        var product = send(HttpMethod.GET, "/api/products/p1", CLIENT);
        verify(chain).filter(product);
    }
}
