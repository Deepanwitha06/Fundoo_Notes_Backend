package com.fundoo.notes.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link JwtTokenService} covering token issuance, subject extraction,
 * validation, expiration, and secret configuration enforcement.
 *
 * @author Deepanwitha
 */
class JwtTokenServiceTest {

    private JwtTokenService jwtTokenService;

    private final String testBase64Secret = Base64.getEncoder().encodeToString(
            "TEST_SIGNING_SECRET_KEY_32_BYTES".getBytes()
    );

    @BeforeEach
    void initializeTokenService() {
        jwtTokenService = new JwtTokenService(testBase64Secret, 60000);
    }

    @Test
    void shouldGenerateTokenSuccessfully() {
        String issuedToken = jwtTokenService.issueToken("user@example.com");

        assertNotNull(issuedToken);
        assertFalse(issuedToken.isBlank());
    }

    @Test
    void shouldExtractSubjectFromToken() {
        String issuedToken = jwtTokenService.issueToken("user@example.com");

        String extractedEmail = jwtTokenService.extractUserEmail(issuedToken);

        assertEquals("user@example.com", extractedEmail);
    }

    @Test
    void shouldValidateCorrectToken() {
        String issuedToken = jwtTokenService.issueToken("user@example.com");

        assertTrue(jwtTokenService.validateToken(issuedToken));
    }

    @Test
    void shouldRejectInvalidToken() {
        assertFalse(jwtTokenService.validateToken("invalid.token.value"));
    }

    @Test
    void shouldRejectExpiredToken() {
        JwtTokenService expiredTokenService = new JwtTokenService(testBase64Secret, -1000);
        String expiredToken = expiredTokenService.issueToken("user@example.com");

        assertFalse(expiredTokenService.validateToken(expiredToken));
    }

    @Test
    void shouldRejectBlankSecretConfiguration() {
        assertThrows(
                IllegalStateException.class,
                () -> new JwtTokenService("   ", 60000)
        );
    }
}
