package com.fundoo.notes.dto.response;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standardized API error response structure returned by {@code GlobalExceptionHandler}.
 *
 * @author Deepanwitha
 */
public class ApiErrorResponseDto {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> validationErrors;

    public ApiErrorResponseDto() {
    }

    public ApiErrorResponseDto(
            LocalDateTime errorTimestamp,
            int httpStatusCode,
            String errorReason,
            String errorMessage,
            String requestPath,
            Map<String, String> fieldValidationErrors) {
        this.timestamp = errorTimestamp;
        this.status = httpStatusCode;
        this.error = errorReason;
        this.message = errorMessage;
        this.path = requestPath;
        this.validationErrors = fieldValidationErrors;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime errorTimestamp) {
        this.timestamp = errorTimestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int httpStatusCode) {
        this.status = httpStatusCode;
    }

    public String getError() {
        return error;
    }

    public void setError(String errorReason) {
        this.error = errorReason;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String errorMessage) {
        this.message = errorMessage;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String requestPath) {
        this.path = requestPath;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(Map<String, String> fieldValidationErrors) {
        this.validationErrors = fieldValidationErrors;
    }
}
