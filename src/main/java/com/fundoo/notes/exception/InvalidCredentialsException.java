package com.fundoo.notes.exception;

/**
 * Exception thrown when authentication fails due to invalid credentials,
 * missing authorization headers, or expired/malformed JWT tokens.
 *
 * @author Deepanwitha
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String errorMessage) {
        super(errorMessage);
    }
}
