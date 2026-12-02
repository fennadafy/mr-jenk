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
                                                .path("/api/auth/**", "/api/users/**", "/api/admin/**")
                                                .uri("lb://user-service"))
                                .route("media-service", r -> r
                                                .path("/api/media/images/**")
                                                .uri("lb://media-service"))
                                .route("product-service", r -> r
                                                // .path("/api/miapp/products/**")
                                                .path("/api/miapp/products", "/api/miapp/products/**")
                                                .uri("lb://product-service"))
                                .build();
        }
}
