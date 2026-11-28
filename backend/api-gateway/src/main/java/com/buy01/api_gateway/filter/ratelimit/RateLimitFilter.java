package com.buy01.api_gateway.filter.ratelimit;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.buy01.api_gateway.dto.ApiError;

import reactor.core.publisher.Mono;

@Component
public class RateLimitFilter implements GlobalFilter , Ordered{

    private final RateLimitConfig rateLimitConfig;

    public RateLimitFilter(RateLimitConfig rateLimitConfig) {
        this.rateLimitConfig = rateLimitConfig;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        ServerHttpRequest request = exchange.getRequest();

        // CORS preflight requests are not counted
        if (request.getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        PathContainer path = request.getPath().pathWithinApplication();
        String client = clientIp(request);

        for (RateLimitRule rule : rateLimitConfig.getRules()) {

            if (!rule.pattern().matches(path)) {
                continue;
            }

            int count = rule.counters()
                    .get(client, key -> new AtomicInteger())
                    .incrementAndGet();

            if (count > rule.maxRequests()) {
                return tooManyRequests(exchange, rule);
            }
        }

        return chain.filter(exchange);
    }

    private static String clientIp(ServerHttpRequest request) {
        InetSocketAddress address = request.getRemoteAddress();

        return address == null || address.getAddress() == null
                ? "unknown"
                : address.getAddress().getHostAddress();
    }

    private Mono<Void> tooManyRequests(
            ServerWebExchange exchange,
            RateLimitRule rule) {

        ServerHttpResponse response = exchange.getResponse();

        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().set(
                HttpHeaders.RETRY_AFTER,
                String.valueOf(rule.windowSeconds()));

        return ApiError.write(
                exchange,
                HttpStatus.TOO_MANY_REQUESTS,
                "Too many requests, try again later");
    }
    @Override public int getOrder() { return Ordered.HIGHEST_PRECEDENCE; }
}
