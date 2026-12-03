package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.UserRegisterRequestDto;
import com.fundoo.notes.dto.response.UserResponseDto;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link UserServiceImpl}.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void shouldRegisterUserSuccessfully() {
        UserRegisterRequestDto registrationRequest = new UserRegisterRequestDto();
        registrationRequest.setFirstName("Deepanwitha");
        registrationRequest.setEmail("deepanwitha@example.com");
        registrationRequest.setPassword("Password123");

        when(userRepository.findByEmail(registrationRequest.getEmail()))
                .thenReturn(Optional.empty());

        User persistedUser = new User();
        persistedUser.setId(1L);
        persistedUser.setFirstName("Deepanwitha");
        persistedUser.setEmail("deepanwitha@example.com");
        persistedUser.setPassword("Password123");

        when(userRepository.save(any(User.class))).thenReturn(persistedUser);

        UserResponseDto registeredUser = userService.registerUser(registrationRequest);

        assertEquals(1L, registeredUser.getId());
        assertEquals("Deepanwitha", registeredUser.getFirstName());
        assertEquals("deepanwitha@example.com", registeredUser.getEmail());
        verify(userRepository).save(any(User.class));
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
                IllegalArgumentException.class,
                () -> userService.registerUser(registrationRequest)
        );

        verify(userRepository, never()).save(any(User.class));
    }
}
