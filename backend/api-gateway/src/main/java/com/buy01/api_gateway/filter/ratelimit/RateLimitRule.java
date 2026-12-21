package com.buy01.api_gateway.filter.ratelimit;

import java.time.Duration;

import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;

public record RateLimitRule(
        String name,
        PathPattern pattern,
        int capacity,
        Duration refillPeriod,
        Cache<String, Bucket> buckets) {

    public static RateLimitRule create(String name, String path, int capacity, Duration refillPeriod) {
        return new RateLimitRule(
                name,
                PathPatternParser.defaultInstance.parse(path),
                capacity,
                refillPeriod,
                Caffeine.newBuilder()
                        .expireAfterAccess(refillPeriod)    // automatically remove a client's TokenBucket from memory if that client hasn't accessed it for the configured duration  
                        .maximumSize(100_000)              
                        .build());
    }

    public Bucket bucketFor(String client) {
        return buckets.get(client, key -> newBucket());
    }

    private Bucket newBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(capacity)                         
                .refillGreedy(capacity, refillPeriod)
                .build();
        return Bucket.builder().addLimit(limit).build();
    }
}