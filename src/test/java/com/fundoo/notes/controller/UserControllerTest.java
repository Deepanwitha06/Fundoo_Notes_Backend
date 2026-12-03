package com.fundoo.notes.controller;

import com.fundoo.notes.dto.request.LoginRequestDto;
import com.fundoo.notes.dto.request.UserRegisterRequestDto;
import com.fundoo.notes.dto.response.LoginResponseDto;
import com.fundoo.notes.dto.response.UserResponseDto;
import com.fundoo.notes.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserController} covering registration and login endpoints.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void shouldReturnCreatedWhenRegistrationSucceeds() {
        UserRegisterRequestDto registrationRequest = new UserRegisterRequestDto();
        UserResponseDto expectedResponse =
                new UserResponseDto(1L, "Deepanwitha", "deepanwitha@example.com");

        when(userService.registerUser(registrationRequest)).thenReturn(expectedResponse);

        ResponseEntity<UserResponseDto> responseEntity =
                userController.registerUser(registrationRequest);

        assertEquals(HttpStatus.CREATED, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals(1L, responseEntity.getBody().getId());
    }

    @Test
    void shouldReturnOkWhenLoginSucceeds() {
        LoginRequestDto loginRequest = new LoginRequestDto();
        LoginResponseDto expectedResponse =
                new LoginResponseDto("sample.jwt.token", "Login successful");

        when(userService.authenticateUser(loginRequest)).thenReturn(expectedResponse);

        ResponseEntity<LoginResponseDto> responseEntity =
                userController.authenticateUser(loginRequest);

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals("sample.jwt.token", responseEntity.getBody().getToken());
    }
}
