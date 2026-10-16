package com.buy01.user_service.config;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtIssuerValidator;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Configuration
public class JwtConfig {

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret must be at least 32 bytes");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    // tells Spring how to generate and sign new JWT tokens using your secret key
    @Bean
    public JwtEncoder jwtEncoder(SecretKey key) {
        // new ImmutableSecret<>(key) => A class from Nimbus library, which Spring
        // Security uses for cryptographic operations.
        // Spring Security's architecture expects a JWKSource (JSON Web Key Source) so
        // ImmutableSecret use to telling Spring: "Here is a fixed, immutable secret key
        // that you should always use for signing tokens."
        // Why it's used: new NimbusJwtEncoder => It takes the key source
        // (ImmutableSecret) and provides clean methods to create and sign JWT tokens
        // (encoding payload data into a signed string token)
        // NimbusJwtEncoder What it is: Spring Security's official implementation of the
        // JwtEncoder interface.
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey key) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        // decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
        //         new JwtTimestampValidator(Duration.ZERO), // no grace period
        //         new JwtIssuerValidator("buy-01")));
        return decoder;
    }
}