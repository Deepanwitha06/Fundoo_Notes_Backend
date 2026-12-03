package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.UserRegisterRequestDto;
import com.fundoo.notes.dto.response.UserResponseDto;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.UserService;
import org.springframework.stereotype.Service;

/**
 * Default implementation of {@link UserService} handling user registration.
 *
 * @author Deepanwitha
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDto registerUser(UserRegisterRequestDto registrationRequest) {
        if (userRepository.findByEmail(registrationRequest.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }

        User newUser = new User();
        newUser.setFirstName(registrationRequest.getFirstName());
        newUser.setEmail(registrationRequest.getEmail());
        newUser.setPassword(registrationRequest.getPassword());

        User persistedUser = userRepository.save(newUser);

        return new UserResponseDto(
                persistedUser.getId(),
                persistedUser.getFirstName(),
                persistedUser.getEmail()
        );
    }
}
