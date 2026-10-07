package com.buy01.api_gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("test-route", r -> r
                .path("/test/**")
                .filters(f -> f.stripPrefix(1))
                .uri("http://localhost:8090"))
            .build();
    }
}