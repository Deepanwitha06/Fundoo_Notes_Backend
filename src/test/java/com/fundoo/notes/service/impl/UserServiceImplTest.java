package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.LoginRequestDto;
import com.fundoo.notes.dto.request.UserRegisterRequestDto;
import com.fundoo.notes.dto.response.LoginResponseDto;
import com.fundoo.notes.dto.response.UserResponseDto;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.event.UserRegistrationEvent;
import com.fundoo.notes.exception.DuplicateEmailException;
import com.fundoo.notes.exception.InvalidCredentialsException;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.PasswordService;
import com.fundoo.notes.service.TokenService;
import com.fundoo.notes.service.UserRegistrationEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserServiceImpl} verifying password hashing,
 * duplicate email prevention, and JWT issuance.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordService passwordService;

    @Mock
    private TokenService tokenService;

    @Mock
    private UserRegistrationEventPublisher registrationEventPublisher;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldRegisterUserWithEncodedPassword() {
        UserRegisterRequestDto registrationRequest = new UserRegisterRequestDto();
        registrationRequest.setFirstName("Deepanwitha");
        registrationRequest.setEmail("deepanwitha@example.com");
        registrationRequest.setPassword("Password123");

        when(userRepository.findByEmail(registrationRequest.getEmail()))
                .thenReturn(Optional.empty());
        when(passwordService.hashPassword("Password123"))
                .thenReturn("$2a$10$encodedPasswordHash");

        User persistedUser = new User();
        persistedUser.setId(1L);
        persistedUser.setFirstName("Deepanwitha");
        persistedUser.setEmail("deepanwitha@example.com");
        persistedUser.setPassword("$2a$10$encodedPasswordHash");

        when(userRepository.save(any(User.class))).thenReturn(persistedUser);

        UserResponseDto registeredUser = userService.registerUser(registrationRequest);

        assertEquals(1L, registeredUser.getId());
        assertEquals("Deepanwitha", registeredUser.getFirstName());
        assertEquals("deepanwitha@example.com", registeredUser.getEmail());

        verify(passwordService).hashPassword("Password123");
        verify(userRepository).save(any(User.class));
        verify(registrationEventPublisher).publishRegistrationEvent(any(UserRegistrationEvent.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        UserRegisterRequestDto registrationRequest = new UserRegisterRequestDto();
        registrationRequest.setFirstName("Deepanwitha");
        registrationRequest.setEmail("deepanwitha@example.com");
        registrationRequest.setPassword("Password123");

        when(userRepository.findByEmail(registrationRequest.getEmail()))
                .thenReturn(Optional.of(new User()));

        assertThrows(
                DuplicateEmailException.class,
                () -> userService.registerUser(registrationRequest)
        );

        verify(passwordService, never()).hashPassword(anyString());
        verify(userRepository, never()).save(any(User.class));
        verify(registrationEventPublisher, never()).publishRegistrationEvent(any(UserRegistrationEvent.class));
    }

    @Test
    void shouldLoginSuccessfullyWithCorrectPassword() {
        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail("deepanwitha@example.com");
        loginRequest.setPassword("Password123");

        User existingUser = new User();
        existingUser.setId(1L);
        existingUser.setFirstName("Deepanwitha");
        existingUser.setEmail("deepanwitha@example.com");
        existingUser.setPassword("$2a$10$encodedPasswordHash");

        when(userRepository.findByEmail(loginRequest.getEmail()))
                .thenReturn(Optional.of(existingUser));
        when(passwordService.verifyPassword("Password123", "$2a$10$encodedPasswordHash"))
                .thenReturn(true);
        when(tokenService.issueToken("deepanwitha@example.com"))
                .thenReturn("sample.jwt.token");

        LoginResponseDto loginResponse = userService.authenticateUser(loginRequest);

        assertEquals("sample.jwt.token", loginResponse.getToken());
        assertEquals("Login successful", loginResponse.getMessage());

        verify(passwordService).verifyPassword("Password123", "$2a$10$encodedPasswordHash");
        verify(tokenService).issueToken("deepanwitha@example.com");
    }

    @Test
    void shouldRejectLoginForUnknownEmail() {
        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail("unknown@example.com");
        loginRequest.setPassword("Password123");

        when(userRepository.findByEmail(loginRequest.getEmail()))
                .thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.authenticateUser(loginRequest)
        );

        verify(passwordService, never()).verifyPassword(anyString(), anyString());
        verify(tokenService, never()).issueToken(anyString());
    }

    @Test
    void shouldRejectLoginForIncorrectPassword() {
        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail("deepanwitha@example.com");
        loginRequest.setPassword("WrongPassword");

        User existingUser = new User();
        existingUser.setEmail("deepanwitha@example.com");
        existingUser.setPassword("$2a$10$encodedPasswordHash");

        when(userRepository.findByEmail(loginRequest.getEmail()))
                .thenReturn(Optional.of(existingUser));
        when(passwordService.verifyPassword("WrongPassword", "$2a$10$encodedPasswordHash"))
                .thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> userService.authenticateUser(loginRequest)
        );

        verify(tokenService, never()).issueToken(anyString());
    }
}
