package com.buy01.api_gateway;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.PathContainer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import reactor.core.publisher.Mono;


@Component
public class RateLimitFilter  implements GlobalFilter{

    private record Rule(String name, PathPattern pattern, int maxRequests, long windowSeconds,
            Cache<String, AtomicInteger> counters) {}

    private static Rule rule(String name, String path, int max, Duration window) {
        return new Rule(name, PathPatternParser.defaultInstance.parse(path), max, window.toSeconds(),
                Caffeine.newBuilder().expireAfterWrite(window).maximumSize(100_000).build());
    }

    private final List<Rule> rules = List.of(
        rule("login", "/api/admin/users/**", 5, Duration.ofMinutes(1)),
        rule("login", "/api/auth/login", 5, Duration.ofMinutes(1)),
        rule("login", "/api/users/**", 5, Duration.ofMinutes(1)),
        rule("signup", "/api/auth/signup", 10, Duration.ofMinutes(1)));

    //to do: Spring WebFlux?Spring Gateway? read about!!
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        if (request.getMethod() == HttpMethod.OPTIONS) {     // CORS preflight is never counted
            return chain.filter(exchange);
        }
        PathContainer path = request.getPath().pathWithinApplication();
        String client = clientIp(request);

        for (Rule rule : rules) {
            if (!rule.pattern().matches(path)) {
                continue;
            }
            int count = rule.counters()
            .get(client, k -> new AtomicInteger())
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
                ? "unknown" : address.getAddress().getHostAddress();
    }

    private Mono<Void> tooManyRequests(ServerWebExchange exchange, Rule rule) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        //set haw much time clt need to wait to send new request
        response.getHeaders().set(HttpHeaders.RETRY_AFTER, String.valueOf(rule.windowSeconds()));

        String json = "{\"timestamp\":\"" + Instant.now()
                + "\",\"status\":429,\"error\":\"Too Many Requests\""
                + ",\"message\":\"Too many requests, try again later\""
                + ",\"path\":\"" + exchange.getRequest().getPath().value().replaceAll("[\"\\\\]", "")
                + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }
}
