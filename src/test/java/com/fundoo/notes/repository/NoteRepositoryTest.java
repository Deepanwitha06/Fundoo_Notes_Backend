package com.fundoo.notes.repository;

import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JPA slice tests for {@link NoteRepository} verifying persistence, ownership queries,
 * active-note filtering, and case-insensitive title search.
 *
 * @author Deepanwitha
 */
@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:fundoo_notes_note_repo_test;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class NoteRepositoryTest {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private UserRepository userRepository;

    private User persistTestOwner() {
        User testOwner = new User();
        testOwner.setFirstName("Deepanwitha");
        testOwner.setEmail("test-user-" + UUID.randomUUID() + "@example.com");
        testOwner.setPassword("testPassword");
        return userRepository.save(testOwner);
    }

    @Test
    void shouldSaveNoteSuccessfully() {
        User testOwner = persistTestOwner();
        Note noteToPersist = new Note("Spring Boot", "Repository concepts", testOwner);

        Note persistedNote = noteRepository.save(noteToPersist);

        assertNotNull(persistedNote.getId());
        assertEquals("Spring Boot", persistedNote.getTitle());
        assertEquals("Repository concepts", persistedNote.getDescription());
    }

    @Test
    void shouldFindNotesByUserId() {
        User testOwner = persistTestOwner();

        Note firstNote = new Note("Java", "Java concepts", testOwner);
        Note secondNote = new Note("Spring", "Spring concepts", testOwner);

        noteRepository.save(firstNote);
        noteRepository.save(secondNote);

        List<Note> ownerNotes = noteRepository.findByUserId(testOwner.getId());

        assertEquals(2, ownerNotes.size());
    }

    @Test
    void shouldFindActiveNotesByUserId() {
        User testOwner = persistTestOwner();

        Note activeNote = new Note("Active Note", "Visible note", testOwner);

        Note archivedNote = new Note("Archived Note", "Archived content", testOwner);
        archivedNote.setArchived(true);

        Note trashedNote = new Note("Trashed Note", "Trashed content", testOwner);
        trashedNote.setTrashed(true);

        noteRepository.save(activeNote);
        noteRepository.save(archivedNote);
        noteRepository.save(trashedNote);

        List<Note> activeNotes =
                noteRepository.findByUserIdAndArchivedFalseAndTrashedFalse(testOwner.getId());

        assertEquals(1, activeNotes.size());
        assertEquals("Active Note", activeNotes.get(0).getTitle());
    }

    @Test
    void shouldSearchNotesByTitleIgnoringCase() {
        User testOwner = persistTestOwner();

        Note searchableNote = new Note(
                "Spring Boot Development",
                "Backend development notes",
                testOwner
        );

        noteRepository.save(searchableNote);

        List<Note> matchingNotes = noteRepository.findByUserIdAndTitleContainingIgnoreCase(
                testOwner.getId(),
                "spring"
        );

        assertEquals(1, matchingNotes.size());
        assertEquals("Spring Boot Development", matchingNotes.get(0).getTitle());
    }
}
