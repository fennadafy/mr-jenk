package com.buy01.product_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.config.Customizer;
import com.buy01.product_service.exception.SecurityException;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
        private final SecurityException securityExceptionHandler;

        public SecurityConfig(SecurityException securityExceptionHandler) {
                this.securityExceptionHandler = securityExceptionHandler;
        }

        // decides which authorities can access each endpoint
        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http,
                        JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
                return http
                                .cors(Customizer.withDefaults())
                                .csrf(csrf -> csrf.disable())
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                                                .requestMatchers(HttpMethod.GET, "/api/miapp/products/**").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/miapp/products/**")
                                                .hasRole("SELLER")
                                                .anyRequest().authenticated())
                                // When a request contains a Bearer JWT, validate it and authenticate the
                                // request
                                // activates Spring Security's JWT bearer-token authentication support
                                // .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                                .oauth2ResourceServer(
                                                oauth2 -> oauth2.jwt(jwt -> jwt
                                                                .jwtAuthenticationConverter(jwtAuthenticationConverter))
                                                                .authenticationEntryPoint(securityExceptionHandler)
                                                                .accessDeniedHandler(securityExceptionHandler))
                                .build();
        }
}