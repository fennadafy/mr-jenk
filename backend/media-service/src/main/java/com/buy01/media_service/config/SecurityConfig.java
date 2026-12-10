package com.buy01.media_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import com.buy01.media_service.exception.SecurityException;

import lombok.AllArgsConstructor;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

@Configuration
@AllArgsConstructor
public class SecurityConfig {

        private final SecurityException securityExceptionHandler;

        @Bean
        public SecurityFilterChain securityFilterChain(
                        HttpSecurity http,
                        JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {

                return http
                                .csrf(csrf -> csrf.disable())
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/media/images/products")
                                                .permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/media/images")
                                                .hasRole("SELLER")
                                                .requestMatchers(HttpMethod.GET, "/api/media/images/**").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/api/media/avatars")
                                                .hasRole("SELLER")
                                                .anyRequest().authenticated())
                                .oauth2ResourceServer(oauth2 -> oauth2
                                                .jwt(jwt -> jwt
                                                                .jwtAuthenticationConverter(jwtAuthenticationConverter))
                                                .authenticationEntryPoint(securityExceptionHandler)
                                                .accessDeniedHandler(securityExceptionHandler))
                                .build();
        }
}
