package com.fundoo.notes.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying {@link UserResponseDto} and {@link LoginResponseDto}
 * constructors and property accessors.
 *
 * @author Deepanwitha
 */
class ResponseDtoTest {

    @Test
    void shouldCreateUserResponseSuccessfully() {
        UserResponseDto userResponse = new UserResponseDto(
                1L,
                "Deepanwitha",
                "deepanwitha@example.com"
        );

        assertEquals(1L, userResponse.getId());
        assertEquals("Deepanwitha", userResponse.getFirstName());
        assertEquals("deepanwitha@example.com", userResponse.getEmail());
    }

    @Test
    void shouldUpdateUserResponseFields() {
        UserResponseDto userResponse = new UserResponseDto();

        userResponse.setId(2L);
        userResponse.setFirstName("Sample User");
        userResponse.setEmail("sample@example.com");

        assertEquals(2L, userResponse.getId());
        assertEquals("Sample User", userResponse.getFirstName());
        assertEquals("sample@example.com", userResponse.getEmail());
    }

    @Test
    void shouldCreateLoginResponseSuccessfully() {
        LoginResponseDto loginResponse = new LoginResponseDto(
                "sample-token",
                "Login successful"
        );

        assertEquals("sample-token", loginResponse.getToken());
        assertEquals("Login successful", loginResponse.getMessage());
    }

    @Test
    void shouldUpdateLoginResponseFields() {
        LoginResponseDto loginResponse = new LoginResponseDto();

        loginResponse.setToken("new-token");
        loginResponse.setMessage("Authentication successful");

        assertEquals("new-token", loginResponse.getToken());
        assertEquals("Authentication successful", loginResponse.getMessage());
    }
}
