package com.buy01.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("user-service", r -> r
            //add product and media
                .path("/api/auth/**", "/api/users/**", "/api/admin/**")
                // .filters(f -> f.stripPrefix(1))
                .uri("lb://user-service"))
            .build();
    }
}

