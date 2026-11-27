package com.buy01.user_service.service;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import com.buy01.user_service.model.User;

@Service
public class JwtService {
    private final JwtEncoder encoder;
    private final long expirationSeconds;

    public JwtService(JwtEncoder encoder,
            @Value("${app.jwt.expiration-seconds}") long expirationSeconds) {
        this.encoder = encoder;
        this.expirationSeconds = expirationSeconds;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        System.out.println("==========>" + expirationSeconds);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("buy-01")
                .subject(user.getId())
                .claim("role", "ROLE_" + user.getRole().name())
                .claim("email", user.getEmail())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationSeconds))
                .build();
        // What it does: Creates and builds the JOSE header for the JWT.
        // It explicitly specifies the cryptographic algorithm to use—in this case,
        // HS256 (HMAC using SHA-256).
        // Why it is used: A JWT consists of three parts: the Header, the Payload, and
        // the Signature.
        // The header tells the receiving end how the token was signed so it knows which
        // algorithm to use when verifying it later.
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        // JwtEncoderParameters.from(header, claims) => Bundles your freshly created
        // header and your data (claims, which holds things like the user's username,
        // roles, and expiration date) into a single configuration object.
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }
}