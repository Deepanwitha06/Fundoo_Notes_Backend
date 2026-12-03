package com.fundoo.notes.exception;

/**
 * Exception thrown when a requested note cannot be located
 * or does not belong to the authenticated user.
 *
 * @author Deepanwitha
 */
public class NoteNotFoundException extends RuntimeException {

    public NoteNotFoundException(String errorMessage) {
        super(errorMessage);
    }
}
