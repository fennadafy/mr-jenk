package com.buy01.api_gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http,
            CorsConfigurationSource corsSource,
            RestAuthenticationEntryPoint entryPoint, RestAccessDeniedHandler deniedHandler, ReactiveJwtAuthenticationConverterAdapter jwtConverter) {
        return http
                .cors(c -> c.configurationSource(corsSource))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance()) // stateless
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(deniedHandler))
                .authorizeExchange(a -> a
                        .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .pathMatchers("/api/auth/**", "/actuator/health").permitAll()
                        .pathMatchers("/api/users/me").authenticated() // BEFORE the next line
                        .pathMatchers(HttpMethod.GET, "/api/users/*").permitAll() // public seller data
                        .pathMatchers(HttpMethod.POST, "/api/users/public").permitAll()
                        //  add product and media rule
                        // .pathMatchers(HttpMethod.GET, "/api/products", "/api/products/**").permitAll()
                        // .pathMatchers(HttpMethod.GET, "/api/media/images/**").permitAll()
                        .pathMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyExchange().authenticated())
                .oauth2ResourceServer(o -> o
                        .jwt(j -> j.jwtAuthenticationConverter(jwtConverter))
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(deniedHandler))
                .build();
    }
}