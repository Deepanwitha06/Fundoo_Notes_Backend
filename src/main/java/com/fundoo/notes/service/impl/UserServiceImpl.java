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
import com.fundoo.notes.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Default implementation of {@link UserService} providing BCrypt password hashing,
 * domain exception signaling, JWT authentication, and JMS registration event publishing.
 *
 * @author Deepanwitha
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordService passwordService;
    private final TokenService tokenService;
    private final UserRegistrationEventPublisher registrationEventPublisher;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordService passwordService,
            TokenService tokenService,
            UserRegistrationEventPublisher registrationEventPublisher) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.tokenService = tokenService;
        this.registrationEventPublisher = registrationEventPublisher;
    }

    @Override
    public UserResponseDto registerUser(UserRegisterRequestDto registrationRequest) {
        LOGGER.info("Starting registration for email: {}", registrationRequest.getEmail());

        if (userRepository.findByEmail(registrationRequest.getEmail()).isPresent()) {
            LOGGER.warn("Registration rejected; email already exists: {}", registrationRequest.getEmail());
            throw new DuplicateEmailException("Email is already registered");
        }

        User newUser = new User();
        newUser.setFirstName(registrationRequest.getFirstName());
        newUser.setEmail(registrationRequest.getEmail());
        newUser.setPassword(passwordService.hashPassword(registrationRequest.getPassword()));

        User persistedUser = userRepository.save(newUser);
        LOGGER.info("User registered successfully with ID: {}", persistedUser.getId());

        UserRegistrationEvent registrationEvent = new UserRegistrationEvent(
                persistedUser.getId(),
                persistedUser.getFirstName(),
                persistedUser.getEmail()
        );
        registrationEventPublisher.publishRegistrationEvent(registrationEvent);
        LOGGER.info("Published registration event for user ID: {}", persistedUser.getId());

        return new UserResponseDto(
                persistedUser.getId(),
                persistedUser.getFirstName(),
                persistedUser.getEmail()
        );
    }

    @Override
    public LoginResponseDto authenticateUser(LoginRequestDto loginRequest) {
        LOGGER.info("Authentication attempt for email: {}", loginRequest.getEmail());

        User existingUser = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> {
                    LOGGER.warn("Authentication failed; account not found for email: {}", loginRequest.getEmail());
                    return new InvalidCredentialsException("Invalid email or password");
                });

        boolean isPasswordValid = passwordService.verifyPassword(
                loginRequest.getPassword(),
                existingUser.getPassword()
        );

        if (!isPasswordValid) {
            LOGGER.warn("Authentication failed; invalid password for email: {}", loginRequest.getEmail());
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String accessToken = tokenService.issueToken(existingUser.getEmail());
        LOGGER.info("Authentication succeeded for user ID: {}", existingUser.getId());

        return new LoginResponseDto(accessToken, "Login successful");
    }
}
