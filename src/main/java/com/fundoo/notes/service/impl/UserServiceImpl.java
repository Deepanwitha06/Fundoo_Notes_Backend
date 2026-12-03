package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.LoginRequestDto;
import com.fundoo.notes.dto.request.UserRegisterRequestDto;
import com.fundoo.notes.dto.response.LoginResponseDto;
import com.fundoo.notes.dto.response.UserResponseDto;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.PasswordService;
import com.fundoo.notes.service.TokenService;
import com.fundoo.notes.service.UserService;
import org.springframework.stereotype.Service;

/**
 * Default implementation of {@link UserService} providing BCrypt password hashing
 * and JWT-based authentication.
 *
 * @author Deepanwitha
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final TokenService tokenService;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordService passwordService,
            TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.tokenService = tokenService;
    }

    @Override
    public UserResponseDto registerUser(UserRegisterRequestDto registrationRequest) {
        if (userRepository.findByEmail(registrationRequest.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        User newUser = new User();
        newUser.setFirstName(registrationRequest.getFirstName());
        newUser.setEmail(registrationRequest.getEmail());
        newUser.setPassword(passwordService.hashPassword(registrationRequest.getPassword()));

        User persistedUser = userRepository.save(newUser);

        return new UserResponseDto(
                persistedUser.getId(),
                persistedUser.getFirstName(),
                persistedUser.getEmail()
        );
    }

    @Override
    public LoginResponseDto authenticateUser(LoginRequestDto loginRequest) {
        User existingUser = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        boolean isPasswordValid = passwordService.verifyPassword(
                loginRequest.getPassword(),
                existingUser.getPassword()
        );

        if (!isPasswordValid) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String accessToken = tokenService.issueToken(existingUser.getEmail());
        return new LoginResponseDto(accessToken, "Login successful");
    }
}
