
package com.buy01.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import org.springframework.web.cors.reactive.CorsConfigurationSource;

import com.buy01.api_gateway.security.RestAccessDeniedHandler;
import com.buy01.api_gateway.security.RestAuthenticationEntryPoint;

@Configuration
public class SecurityConfig {

        @Bean
        public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http,
                        CorsConfigurationSource corsSource,
                        RestAuthenticationEntryPoint entryPoint, RestAccessDeniedHandler deniedHandler,
                        ReactiveJwtAuthenticationConverterAdapter jwtConverter) {
                return http
                                .cors(c -> c.configurationSource(corsSource))
                                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance()) // stateless
                                .exceptionHandling(e -> e
                                                .authenticationEntryPoint(entryPoint)
                                                .accessDeniedHandler(deniedHandler))
                                .authorizeExchange(a -> a
                                                // browser preflight: no token, must be answered
                                                .pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                                                // platform
                                                .pathMatchers("/actuator/health").permitAll()
                                                // user-service
                                                // .pathMatchers("/api/auth/**").permitAll()
                                                // platform: public health checks
                                                .pathMatchers(
                                                                "/actuator/health",
                                                                "/actuator/health/**",
                                                                "/product-service/actuator/health",
                                                                "/product-service/actuator/health/**",
                                                                "/media-service/actuator/health",
                                                                "/media-service/actuator/health/**",
                                                                "/user-service/actuator/health",
                                                                "/user-service/actuator/health/**")
                                                .permitAll()
                                                // .pathMatchers("/user-service/api/auth/**").permitAll()
                                                .pathMatchers("/api/admin/**").hasRole("ADMIN")
                                                .pathMatchers("/api/users/me").authenticated() // BEFORE the one-segment
                                                                                               // rule below
                                                .pathMatchers(HttpMethod.POST, "/api/users/me/avatar").hasRole("SELLER")
                                                .pathMatchers(HttpMethod.GET, "/api/users/*").permitAll() // public
                                                                                                          // seller data
                                                .pathMatchers(HttpMethod.POST, "/api/users/public").permitAll() // public
                                                                                                                // batch
                                                                                                                // of
                                                                                                                // seller
                                                                                                                // data

                                                // product-service (PUT and DELETE fall to the default: the service
                                                // checks ownership)
                                                .pathMatchers(HttpMethod.GET, "/api/miapp/products/**").permitAll()
                                                .pathMatchers(HttpMethod.POST, "/api/miapp/products/**")
                                                .hasRole("SELLER")
                                                // media-service
                                                .pathMatchers("/api/media/avatars/**").denyAll() // internal: only
                                                                                                 // user-service calls
                                                                                                 // it
                                                .pathMatchers(HttpMethod.GET, "/api/media/images/**").permitAll() // list
                                                                                                                  // by
                                                                                                                  // product,
                                                                                                                  // and
                                                                                                                  // the
                                                                                                                  // image
                                                                                                                  // bytes
                                                .pathMatchers(HttpMethod.POST, "/api/media/images/products").permitAll() // public
                                                                                                                         // batch
                                                                                                                         // read
                                                .pathMatchers(HttpMethod.POST, "/api/media/images").hasRole("SELLER")
                                                // everything else needs a valid token (DELETE on images and products,
                                                // new routes ...)
                                                .anyExchange().authenticated())
                                .oauth2ResourceServer(o -> o
                                                .jwt(j -> j.jwtAuthenticationConverter(jwtConverter))
                                                .authenticationEntryPoint(entryPoint)
                                                .accessDeniedHandler(deniedHandler))
                                .build();
        }
}
