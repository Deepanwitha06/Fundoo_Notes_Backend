package com.fundoo.notes.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests verifying {@link Note} constructors, default lifecycle flags,
 * and property accessors.
 *
 * @author Deepanwitha
 */
class NoteTest {

    @Test
    void shouldCreateNoteSuccessfully() {
        User ownerUser = new User();
        ownerUser.setId(1L);

        Note createdNote = new Note(
                "Training Notes",
                "Spring Boot concepts",
                ownerUser
        );

        assertEquals("Training Notes", createdNote.getTitle());
        assertEquals("Spring Boot concepts", createdNote.getDescription());
        assertEquals(ownerUser, createdNote.getUser());

        assertFalse(createdNote.isPinned());
        assertFalse(createdNote.isArchived());
        assertFalse(createdNote.isTrashed());
    }

    @Test
    void shouldSetAndGetNoteFields() {
        Note candidateNote = new Note();
        User ownerUser = new User();
        ownerUser.setId(1L);

        candidateNote.setId(10L);
        candidateNote.setTitle("Java Notes");
        candidateNote.setDescription("Java programming");
        candidateNote.setPinned(true);
        candidateNote.setArchived(true);
        candidateNote.setTrashed(false);
        candidateNote.setUser(ownerUser);

        assertEquals(10L, candidateNote.getId());
        assertEquals("Java Notes", candidateNote.getTitle());
        assertEquals("Java programming", candidateNote.getDescription());
        assertTrue(candidateNote.isPinned());
        assertTrue(candidateNote.isArchived());
        assertFalse(candidateNote.isTrashed());
        assertEquals(ownerUser, candidateNote.getUser());
    }

    @Test
    void shouldCreateEmptyNote() {
        Note emptyNote = new Note();

        assertNull(emptyNote.getId());
        assertNull(emptyNote.getTitle());
        assertNull(emptyNote.getDescription());
        assertNull(emptyNote.getUser());

        assertFalse(emptyNote.isPinned());
        assertFalse(emptyNote.isArchived());
        assertFalse(emptyNote.isTrashed());
    }
}
