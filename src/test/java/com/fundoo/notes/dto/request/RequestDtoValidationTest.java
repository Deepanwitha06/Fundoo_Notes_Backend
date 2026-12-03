package com.fundoo.notes.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Bean Validation tests for {@link UserRegisterRequestDto} and {@link LoginRequestDto}.
 *
 * @author Deepanwitha
 */
class RequestDtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator beanValidator;

    @BeforeAll
    static void initializeValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        beanValidator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void shouldAcceptValidRegistrationDetails() {
        UserRegisterRequestDto registrationRequest = new UserRegisterRequestDto();
        registrationRequest.setFirstName("Deepanwitha");
        registrationRequest.setEmail("deepanwitha@example.com");
        registrationRequest.setPassword("Password123");

        assertTrue(beanValidator.validate(registrationRequest).isEmpty());
    }

    @Test
    void shouldRejectBlankFirstName() {
        UserRegisterRequestDto registrationRequest = new UserRegisterRequestDto();
        registrationRequest.setFirstName(" ");
        registrationRequest.setEmail("deepanwitha@example.com");
        registrationRequest.setPassword("Password123");

        assertFalse(beanValidator.validate(registrationRequest).isEmpty());
    }

    @Test
    void shouldRejectInvalidRegistrationEmail() {
        UserRegisterRequestDto registrationRequest = new UserRegisterRequestDto();
        registrationRequest.setFirstName("Deepanwitha");
        registrationRequest.setEmail("invalid-email");
        registrationRequest.setPassword("Password123");

        assertFalse(beanValidator.validate(registrationRequest).isEmpty());
    }

    @Test
    void shouldRejectBlankRegistrationPassword() {
        UserRegisterRequestDto registrationRequest = new UserRegisterRequestDto();
        registrationRequest.setFirstName("Deepanwitha");
        registrationRequest.setEmail("deepanwitha@example.com");
        registrationRequest.setPassword("");

        assertFalse(beanValidator.validate(registrationRequest).isEmpty());
    }

    @Test
    void shouldAcceptValidLoginDetails() {
        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail("deepanwitha@example.com");
        loginRequest.setPassword("Password123");

        assertTrue(beanValidator.validate(loginRequest).isEmpty());
    }

    @Test
    void shouldRejectInvalidLoginEmail() {
        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail("wrong-email");
        loginRequest.setPassword("Password123");

        assertFalse(beanValidator.validate(loginRequest).isEmpty());
    }

    @Test
    void shouldRejectBlankLoginPassword() {
        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail("deepanwitha@example.com");
        loginRequest.setPassword(" ");

        assertFalse(beanValidator.validate(loginRequest).isEmpty());
    }
}
