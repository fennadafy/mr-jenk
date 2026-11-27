package com.buy01.api_gateway.filter.ratelimit;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

public record RateLimitRule(
        String name,
        PathPattern pattern,
        int maxRequests,
        long windowSeconds,
        Cache<String, AtomicInteger> counters
) {
    public static RateLimitRule create(
            String name,
            String path,
            int maxRequests,
            Duration window) {

        return new RateLimitRule(
                name,
                PathPatternParser.defaultInstance.parse(path),
                maxRequests,
                window.toSeconds(),
                Caffeine.newBuilder()
                        .expireAfterWrite(window)
                        .maximumSize(100_000)
                        .build()
        );
    }
}
