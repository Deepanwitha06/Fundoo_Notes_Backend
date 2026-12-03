package com.fundoo.notes.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying {@link User} entity constructors and property accessors.
 *
 * @author Deepanwitha
 */
class UserTest {

    @Test
    void shouldCreateUserSuccessfully() {
        User registeredUser = new User(
                "Deepanwitha",
                "deepanwitha@example.com",
                "password123"
        );

        assertEquals("Deepanwitha", registeredUser.getFirstName());
        assertEquals("deepanwitha@example.com", registeredUser.getEmail());
        assertEquals("password123", registeredUser.getPassword());
    }

    @Test
    void shouldSetAndGetUserFields() {
        User userAccount = new User();

        userAccount.setId(1L);
        userAccount.setFirstName("Deepanwitha");
        userAccount.setEmail("deepanwitha@example.com");
        userAccount.setPassword("password123");

        assertEquals(1L, userAccount.getId());
        assertEquals("Deepanwitha", userAccount.getFirstName());
        assertEquals("deepanwitha@example.com", userAccount.getEmail());
        assertEquals("password123", userAccount.getPassword());
    }

    @Test
    void shouldCreateEmptyUser() {
        User emptyUser = new User();

        assertNotNull(emptyUser);
        assertNull(emptyUser.getId());
        assertNull(emptyUser.getFirstName());
        assertNull(emptyUser.getEmail());
        assertNull(emptyUser.getPassword());
    }
}
