package com.fundoo.notes.service;

/**
 * Service contract for hashing plain-text passwords and verifying stored hashes.
 *
 * @author Deepanwitha
 */
public interface PasswordService {

    /**
     * Hashes a plain-text password using BCrypt.
     *
     * @param plainTextPassword the user-supplied password
     * @return the salted BCrypt hash
     */
    String hashPassword(String plainTextPassword);

    /**
     * Verifies whether a plain-text password matches a stored BCrypt hash.
     *
     * @param plainTextPassword the user-supplied password
     * @param hashedPassword    the stored BCrypt hash
     * @return {@code true} if the password matches; {@code false} otherwise
     */
    boolean verifyPassword(String plainTextPassword, String hashedPassword);
}
