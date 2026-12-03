package com.fundoo.notes.exception;

import com.fundoo.notes.dto.response.ApiErrorResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized exception handler translating domain, validation, and unexpected
 * runtime exceptions into consistent {@link ApiErrorResponseDto} payloads.
 *
 * @author Deepanwitha
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ApiErrorResponseDto> handleDuplicateEmail(
            DuplicateEmailException duplicateEmailException,
            HttpServletRequest httpRequest) {

        ApiErrorResponseDto errorResponse = buildErrorResponse(
                HttpStatus.CONFLICT,
                duplicateEmailException.getMessage(),
                httpRequest.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler(NoteNotFoundException.class)
    public ResponseEntity<ApiErrorResponseDto> handleNoteNotFound(
            NoteNotFoundException noteNotFoundException,
            HttpServletRequest httpRequest) {

        ApiErrorResponseDto errorResponse = buildErrorResponse(
                HttpStatus.NOT_FOUND,
                noteNotFoundException.getMessage(),
                httpRequest.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiErrorResponseDto> handleInvalidCredentials(
            InvalidCredentialsException invalidCredentialsException,
            HttpServletRequest httpRequest) {

        ApiErrorResponseDto errorResponse = buildErrorResponse(
                HttpStatus.UNAUTHORIZED,
                invalidCredentialsException.getMessage(),
                httpRequest.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponseDto> handleIllegalArgument(
            IllegalArgumentException illegalArgumentException,
            HttpServletRequest httpRequest) {

        ApiErrorResponseDto errorResponse = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                illegalArgumentException.getMessage(),
                httpRequest.getRequestURI(),
                null
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponseDto> handleValidationErrors(
            MethodArgumentNotValidException validationException,
            HttpServletRequest httpRequest) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : validationException.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        ApiErrorResponseDto errorResponse = buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                httpRequest.getRequestURI(),
                fieldErrors
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponseDto> handleGenericException(
            Exception unexpectedException,
            HttpServletRequest httpRequest) {

        ApiErrorResponseDto errorResponse = buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred",
                httpRequest.getRequestURI(),
                null
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    private ApiErrorResponseDto buildErrorResponse(
            HttpStatus httpStatus,
            String errorMessage,
            String requestPath,
            Map<String, String> fieldErrors) {

        return new ApiErrorResponseDto(
                LocalDateTime.now(),
                httpStatus.value(),
                httpStatus.getReasonPhrase(),
                errorMessage,
                requestPath,
                fieldErrors
        );
    }
}
