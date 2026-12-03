package com.fundoo.notes.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PasswordServiceImpl} verifying BCrypt hashing and matching.
 *
 * @author Deepanwitha
 */
class PasswordServiceImplTest {

    private PasswordServiceImpl passwordService;

    @BeforeEach
    void initializePasswordService() {
        PasswordEncoder bcryptEncoder = new BCryptPasswordEncoder();
        passwordService = new PasswordServiceImpl(bcryptEncoder);
    }

    @Test
    void shouldEncodePasswordSuccessfully() {
        String plainTextPassword = "Password123";
        String hashedPassword = passwordService.hashPassword(plainTextPassword);

        assertNotNull(hashedPassword);
        assertNotEquals(plainTextPassword, hashedPassword);
    }

    @Test
    void shouldMatchCorrectPassword() {
        String plainTextPassword = "Password123";
        String hashedPassword = passwordService.hashPassword(plainTextPassword);

        assertTrue(passwordService.verifyPassword(plainTextPassword, hashedPassword));
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String hashedPassword = passwordService.hashPassword("Password123");

        assertFalse(passwordService.verifyPassword("WrongPassword", hashedPassword));
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        String firstHash = passwordService.hashPassword("Password123");
        String secondHash = passwordService.hashPassword("Password123");

        assertNotEquals(firstHash, secondHash);
        assertTrue(passwordService.verifyPassword("Password123", firstHash));
        assertTrue(passwordService.verifyPassword("Password123", secondHash));
    }
}
