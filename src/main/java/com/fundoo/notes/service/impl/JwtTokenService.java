package com.fundoo.notes.service.impl;

import com.fundoo.notes.service.TokenService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * HMAC-SHA256 JWT implementation of {@link TokenService}.
 *
 * @author Deepanwitha
 */
@Service
public class JwtTokenService implements TokenService {

    private final SecretKey hmacSigningKey;
    private final long tokenValidityMillis;

    public JwtTokenService(
            @Value("${app.jwt.secret}") String base64Secret,
            @Value("${app.jwt.expiration-ms}") long tokenValidityMillis) {

        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalStateException(
                    "JWT secret (app.jwt.secret / JWT_SECRET) must be configured as a Base64-encoded 256-bit key"
            );
        }

        byte[] decodedSecretBytes = Decoders.BASE64.decode(base64Secret);
        // HMAC-SHA256 requires a secret key of at least 256 bits (32 bytes).
        this.hmacSigningKey = Keys.hmacShaKeyFor(decodedSecretBytes);
        this.tokenValidityMillis = tokenValidityMillis;
    }

    @Override
    public String issueToken(String userEmail) {
        Date issuedAt = new Date();
        Date expiresAt = new Date(issuedAt.getTime() + tokenValidityMillis);

        return Jwts.builder()
                .subject(userEmail)
                .issuedAt(issuedAt)
                .expiration(expiresAt)
                .signWith(hmacSigningKey)
                .compact();
    }

    @Override
    public String extractUserEmail(String jwtToken) {
        Claims parsedClaims = Jwts.parser()
                .verifyWith(hmacSigningKey)
                .build()
                .parseSignedClaims(jwtToken)
                .getPayload();

        return parsedClaims.getSubject();
    }

    @Override
    public boolean validateToken(String jwtToken) {
        try {
            extractUserEmail(jwtToken);
            return true;
        } catch (JwtException | IllegalArgumentException exception) {
            return false;
        }
    }
}
