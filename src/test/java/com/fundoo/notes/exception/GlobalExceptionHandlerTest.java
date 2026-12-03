package com.fundoo.notes.exception;

import com.fundoo.notes.dto.response.ApiErrorResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link GlobalExceptionHandler} verifying HTTP status codes
 * and standardized {@link ApiErrorResponseDto} payloads.
 *
 * @author Deepanwitha
 */
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private HttpServletRequest mockRequest;

    @BeforeEach
    void initializeHandler() {
        exceptionHandler = new GlobalExceptionHandler();
        mockRequest = mock(HttpServletRequest.class);
        when(mockRequest.getRequestURI()).thenReturn("/api/users/register");
    }

    @Test
    void shouldHandleDuplicateEmailException() {
        DuplicateEmailException duplicateEmailException =
                new DuplicateEmailException("Email is already registered");

        ResponseEntity<ApiErrorResponseDto> responseEntity =
                exceptionHandler.handleDuplicateEmail(duplicateEmailException, mockRequest);

        assertEquals(HttpStatus.CONFLICT, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals(409, responseEntity.getBody().getStatus());
        assertEquals("Email is already registered", responseEntity.getBody().getMessage());
        assertEquals("/api/users/register", responseEntity.getBody().getPath());
    }

    @Test
    void shouldHandleInvalidCredentialsException() {
        InvalidCredentialsException invalidCredentialsException =
                new InvalidCredentialsException("Invalid email or password");

        ResponseEntity<ApiErrorResponseDto> responseEntity =
                exceptionHandler.handleInvalidCredentials(invalidCredentialsException, mockRequest);

        assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals(401, responseEntity.getBody().getStatus());
        assertEquals("Invalid email or password", responseEntity.getBody().getMessage());
    }

    @Test
    void shouldHandleValidationException() {
        MethodArgumentNotValidException validationException =
                mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError emailFieldError = new FieldError(
                "userRegisterRequestDto",
                "email",
                "Enter a valid email address"
        );

        when(validationException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(emailFieldError));

        ResponseEntity<ApiErrorResponseDto> responseEntity =
                exceptionHandler.handleValidationErrors(validationException, mockRequest);

        assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals(400, responseEntity.getBody().getStatus());
        assertEquals("Validation failed", responseEntity.getBody().getMessage());
        assertEquals(
                "Enter a valid email address",
                responseEntity.getBody().getValidationErrors().get("email")
        );
    }

    @Test
    void shouldHandleUnexpectedException() {
        Exception unexpectedException = new RuntimeException("Internal failure");

        ResponseEntity<ApiErrorResponseDto> responseEntity =
                exceptionHandler.handleGenericException(unexpectedException, mockRequest);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals(500, responseEntity.getBody().getStatus());
        assertEquals("An unexpected error occurred", responseEntity.getBody().getMessage());
    }
}
