package com.fundoo.notes.dto.response;

/**
 * Response payload returned upon successful user authentication,
 * containing the issued JWT access token and status message.
 *
 * @author Deepanwitha
 */
public class LoginResponseDto {

    private String token;
    private String message;

    public LoginResponseDto() {
    }

    public LoginResponseDto(String accessToken, String statusMessage) {
        this.token = accessToken;
        this.message = statusMessage;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String accessToken) {
        this.token = accessToken;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String statusMessage) {
        this.message = statusMessage;
    }
}
