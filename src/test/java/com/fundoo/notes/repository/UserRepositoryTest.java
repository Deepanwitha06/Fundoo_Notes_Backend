package com.fundoo.notes.repository;

import com.fundoo.notes.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for {@link UserRepository} CRUD and email lookup operations.
 *
 * @author Deepanwitha
 */
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:fundoo_notes_user_repo_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.jwt.secret=VEVTVF9KVVNUX0ZPUl9VTklUX1RFU1RTX09OTFlfMzJC",
        "spring.jms.listener.auto-startup=false",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveUserSuccessfully() {
        String generatedEmail = "test-" + UUID.randomUUID() + "@example.com";

        User candidateUser = new User(
                "Deepanwitha",
                generatedEmail,
                "password123"
        );

        User persistedUser = userRepository.save(candidateUser);

        assertNotNull(persistedUser.getId());
        assertEquals("Deepanwitha", persistedUser.getFirstName());
        assertEquals(generatedEmail, persistedUser.getEmail());
    }

    @Test
    void shouldFindUserByEmail() {
        String generatedEmail = "test-" + UUID.randomUUID() + "@example.com";

        User candidateUser = new User(
                "Deepanwitha",
                generatedEmail,
                "password123"
        );

        userRepository.save(candidateUser);

        Optional<User> lookupResult = userRepository.findByEmail(generatedEmail);

        assertTrue(lookupResult.isPresent());
        assertEquals(generatedEmail, lookupResult.get().getEmail());
    }

    @Test
    void shouldReturnEmptyWhenEmailDoesNotExist() {
        String missingEmail = "missing-" + UUID.randomUUID() + "@example.com";

        Optional<User> lookupResult = userRepository.findByEmail(missingEmail);

        assertTrue(lookupResult.isEmpty());
    }

    @Test
    void shouldFindUserById() {
        String generatedEmail = "test-" + UUID.randomUUID() + "@example.com";

        User candidateUser = new User(
                "Deepanwitha",
                generatedEmail,
                "password123"
        );

        User persistedUser = userRepository.save(candidateUser);

        Optional<User> lookupResult = userRepository.findById(persistedUser.getId());

        assertTrue(lookupResult.isPresent());
        assertEquals(persistedUser.getId(), lookupResult.get().getId());
    }
}
