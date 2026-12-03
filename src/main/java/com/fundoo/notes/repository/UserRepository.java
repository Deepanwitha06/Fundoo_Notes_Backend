package com.fundoo.notes.repository;

import com.fundoo.notes.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data JPA repository for persisting and querying {@link User} entities.
 *
 * @author Deepanwitha
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Looks up a registered user by their unique email address.
     *
     * @param emailAddress the email address to search for
     * @return an {@link Optional} containing the matching user, or empty if none exists
     */
    Optional<User> findByEmail(String emailAddress);
}
