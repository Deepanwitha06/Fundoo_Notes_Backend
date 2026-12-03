package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.UserRegisterRequestDto;
import com.fundoo.notes.dto.response.UserResponseDto;

/**
 * Business service contract for user account management operations.
 *
 * @author Deepanwitha
 */
public interface UserService {

    /**
     * Registers a new user account and returns non-sensitive account details.
     *
     * @param registrationRequest validated registration payload
     * @return safe user response without credential fields
     */
    UserResponseDto registerUser(UserRegisterRequestDto registrationRequest);
}
