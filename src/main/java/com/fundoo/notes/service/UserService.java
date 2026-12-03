package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.LoginRequestDto;
import com.fundoo.notes.dto.request.UserRegisterRequestDto;
import com.fundoo.notes.dto.response.LoginResponseDto;
import com.fundoo.notes.dto.response.UserResponseDto;

/**
 * Business service contract for user registration and authentication.
 *
 * @author Deepanwitha
 */
public interface UserService {

    /**
     * Registers a new user account with a BCrypt-hashed password and returns
     * non-sensitive account details.
     *
     * @param registrationRequest validated registration payload
     * @return safe user response without credential fields
     */
    UserResponseDto registerUser(UserRegisterRequestDto registrationRequest);

    /**
     * Authenticates user credentials and issues a signed JWT access token.
     *
     * @param loginRequest validated login payload
     * @return authentication response containing the issued JWT token
     */
    LoginResponseDto authenticateUser(LoginRequestDto loginRequest);
}
