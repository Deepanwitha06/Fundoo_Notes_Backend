package com.fundoo.notes.repository;

import com.fundoo.notes.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for persisting, retrieving, and filtering {@link Note} entities.
 *
 * @author Deepanwitha
 */
@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {

    /**
     * Retrieves all notes owned by a given user regardless of lifecycle state.
     *
     * @param userId owner user identifier
     * @return list of matching notes
     */
    List<Note> findByUserId(Long userId);

    /**
     * Retrieves active notes (neither archived nor trashed) owned by a given user.
     *
     * @param userId owner user identifier
     * @return list of active notes
     */
    List<Note> findByUserIdAndArchivedFalseAndTrashedFalse(Long userId);

    /**
     * Searches a user's notes by title fragment using case-insensitive matching.
     *
     * @param userId        owner user identifier
     * @param searchKeyword substring to match against note titles
     * @return list of matching notes
     */
    List<Note> findByUserIdAndTitleContainingIgnoreCase(Long userId, String searchKeyword);
}
