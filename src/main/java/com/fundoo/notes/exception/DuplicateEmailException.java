package com.fundoo.notes.exception;

/**
 * Exception thrown when attempting to register with an email address
 * that is already associated with an existing account.
 *
 * @author Deepanwitha
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String errorMessage) {
        super(errorMessage);
    }
}
