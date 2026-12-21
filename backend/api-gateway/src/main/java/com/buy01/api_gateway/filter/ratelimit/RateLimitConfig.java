package com.buy01.api_gateway.filter.ratelimit;

import java.time.Duration;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class RateLimitConfig {

    private final List<RateLimitRule> rules = List.of(
        RateLimitRule.create("login",  "/api/auth/login",       5,  Duration.ofMinutes(1)),   
        RateLimitRule.create("signup", "/api/auth/signup",     10,  Duration.ofMinutes(1)),  
        RateLimitRule.create("avatar", "/api/users/me/avatar", 5,  Duration.ofMinutes(1)),   
        RateLimitRule.create("users",  "/api/users/**",        20,  Duration.ofMinutes(1)));  

    public List<RateLimitRule> getRules() {
        return rules;
    }
}
