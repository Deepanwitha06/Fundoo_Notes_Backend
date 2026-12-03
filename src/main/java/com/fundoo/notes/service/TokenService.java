package com.fundoo.notes.service;

/**
 * Service contract for issuing, validating, and extracting claims from JWT access tokens.
 *
 * @author Deepanwitha
 */
public interface TokenService {

    /**
     * Generates a signed JWT access token for the specified user email subject.
     *
     * @param userEmail the authenticated user's email address
     * @return compact signed JWT string
     */
    String issueToken(String userEmail);

    /**
     * Extracts the subject claim (user email) from a verified JWT token.
     *
     * @param jwtToken compact JWT string
     * @return the subject email embedded in the token
     */
    String extractUserEmail(String jwtToken);

    /**
     * Validates the token signature and expiration timestamp.
     *
     * @param jwtToken compact JWT string
     * @return {@code true} if the token is syntactically valid, signed, and unexpired
     */
    boolean validateToken(String jwtToken);
}
