package com.fundoo.notes;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Utility test verifying BCrypt password hash generation for sample credentials.
 *
 * @author Deepanwitha
 */
class PasswordHashGeneratorTest {

    @Test
    void generatePasswordHash() {
        BCryptPasswordEncoder bcryptEncoder = new BCryptPasswordEncoder();
        String encodedHash = bcryptEncoder.encode("Fundoo@123");

        assertNotNull(encodedHash);
        assertTrue(bcryptEncoder.matches("Fundoo@123", encodedHash));
    }
}
