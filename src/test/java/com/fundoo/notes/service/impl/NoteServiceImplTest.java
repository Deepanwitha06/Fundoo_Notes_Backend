package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.NoteRequestDto;
import com.fundoo.notes.dto.response.NoteResponseDto;
import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.exception.InvalidCredentialsException;
import com.fundoo.notes.exception.NoteNotFoundException;
import com.fundoo.notes.repository.NoteRepository;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NoteServiceImpl} covering creation, listing,
 * pin/archive/trash state toggling, and ownership checks.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class NoteServiceImplTest {

    @Mock
    private NoteRepository noteRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private NoteServiceImpl noteService;

    @Test
    void shouldCreateNoteSuccessfully() {
        String accessToken = "sample.jwt.token";

        User ownerUser = new User();
        ownerUser.setId(1L);
        ownerUser.setEmail("deepanwitha@example.com");

        NoteRequestDto noteRequest = new NoteRequestDto();
        noteRequest.setTitle("My First Note");
        noteRequest.setDescription("Testing note creation");

        when(tokenService.validateToken(accessToken)).thenReturn(true);
        when(tokenService.extractUserEmail(accessToken)).thenReturn("deepanwitha@example.com");
        when(userRepository.findByEmail("deepanwitha@example.com")).thenReturn(Optional.of(ownerUser));

        when(noteRepository.save(any(Note.class))).thenAnswer(invocation -> {
            Note noteToSave = invocation.getArgument(0);
            noteToSave.setId(10L);
            return noteToSave;
        });

        NoteResponseDto createdNote = noteService.createNote(noteRequest, accessToken);

        assertNotNull(createdNote);
        assertEquals(10L, createdNote.getId());
        assertEquals("My First Note", createdNote.getTitle());
        assertEquals("Testing note creation", createdNote.getDescription());
        assertFalse(createdNote.isPinned());
        assertFalse(createdNote.isArchived());
        assertFalse(createdNote.isTrashed());

        ArgumentCaptor<Note> noteCaptor = ArgumentCaptor.forClass(Note.class);
        verify(noteRepository).save(noteCaptor.capture());
        assertEquals(1L, noteCaptor.getValue().getUser().getId());
    }

    @Test
    void shouldRejectNoteCreationWithInvalidToken() {
        NoteRequestDto noteRequest = new NoteRequestDto();
        noteRequest.setTitle("Test Note");
        noteRequest.setDescription("Invalid token test");

        when(tokenService.validateToken("invalid.jwt")).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> noteService.createNote(noteRequest, "invalid.jwt")
        );

        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void shouldRejectNoteCreationWithMissingToken() {
        NoteRequestDto noteRequest = new NoteRequestDto();
        noteRequest.setTitle("Test Note");

        assertThrows(
                InvalidCredentialsException.class,
                () -> noteService.createNote(noteRequest, null)
        );

        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void shouldRejectTokenWhenUserDoesNotExist() {
        NoteRequestDto noteRequest = new NoteRequestDto();
        noteRequest.setTitle("Test Note");

        when(tokenService.validateToken("sample.jwt.token")).thenReturn(true);
        when(tokenService.extractUserEmail("sample.jwt.token")).thenReturn("unknown@example.com");
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(
                InvalidCredentialsException.class,
                () -> noteService.createNote(noteRequest, "sample.jwt.token")
        );

        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void shouldGetAllNotesForAuthenticatedUser() {
        String accessToken = "sample.jwt.token";

        User ownerUser = new User();
        ownerUser.setId(1L);
        ownerUser.setEmail("deepanwitha@example.com");

        Note firstNote = new Note();
        firstNote.setId(10L);
        firstNote.setTitle("Java Notes");
        firstNote.setDescription("Spring Boot concepts");
        firstNote.setUser(ownerUser);

        Note secondNote = new Note();
        secondNote.setId(11L);
        secondNote.setTitle("DBMS Notes");
        secondNote.setDescription("SQL concepts");
        secondNote.setUser(ownerUser);

        when(tokenService.validateToken(accessToken)).thenReturn(true);
        when(tokenService.extractUserEmail(accessToken)).thenReturn("deepanwitha@example.com");
        when(userRepository.findByEmail("deepanwitha@example.com")).thenReturn(Optional.of(ownerUser));
        when(noteRepository.findByUserId(1L)).thenReturn(List.of(firstNote, secondNote));

        List<NoteResponseDto> userNotes = noteService.fetchUserNotes(accessToken);

        assertNotNull(userNotes);
        assertEquals(2, userNotes.size());
        assertEquals("Java Notes", userNotes.get(0).getTitle());
        assertEquals("DBMS Notes", userNotes.get(1).getTitle());
        verify(noteRepository).findByUserId(1L);
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoNotes() {
        String accessToken = "sample.jwt.token";

        User ownerUser = new User();
        ownerUser.setId(1L);
        ownerUser.setEmail("deepanwitha@example.com");

        when(tokenService.validateToken(accessToken)).thenReturn(true);
        when(tokenService.extractUserEmail(accessToken)).thenReturn("deepanwitha@example.com");
        when(userRepository.findByEmail("deepanwitha@example.com")).thenReturn(Optional.of(ownerUser));
        when(noteRepository.findByUserId(1L)).thenReturn(List.of());

        List<NoteResponseDto> userNotes = noteService.fetchUserNotes(accessToken);

        assertNotNull(userNotes);
        assertTrue(userNotes.isEmpty());
    }

    private Note prepareNoteForStateTest(Long noteId) {
        String accessToken = "sample.jwt.token";

        User ownerUser = new User();
        ownerUser.setId(1L);
        ownerUser.setEmail("deepanwitha@example.com");

        Note candidateNote = new Note();
        candidateNote.setId(noteId);
        candidateNote.setTitle("Testing Note");
        candidateNote.setDescription("Testing note state changes");
        candidateNote.setUser(ownerUser);

        when(tokenService.validateToken(accessToken)).thenReturn(true);
        when(tokenService.extractUserEmail(accessToken)).thenReturn("deepanwitha@example.com");
        when(userRepository.findByEmail("deepanwitha@example.com")).thenReturn(Optional.of(ownerUser));
        when(noteRepository.findById(noteId)).thenReturn(Optional.of(candidateNote));
        when(noteRepository.save(any(Note.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        return candidateNote;
    }

    @Test
    void shouldPinNoteSuccessfully() {
        Note candidateNote = prepareNoteForStateTest(10L);

        NoteResponseDto updatedNote = noteService.toggleNotePinStatus(10L, "sample.jwt.token");

        assertTrue(updatedNote.isPinned());
        verify(noteRepository).save(candidateNote);
    }

    @Test
    void shouldUnpinNoteSuccessfully() {
        Note candidateNote = prepareNoteForStateTest(10L);
        candidateNote.setPinned(true);

        NoteResponseDto updatedNote = noteService.toggleNotePinStatus(10L, "sample.jwt.token");

        assertFalse(updatedNote.isPinned());
        verify(noteRepository).save(candidateNote);
    }

    @Test
    void shouldArchiveNoteSuccessfully() {
        Note candidateNote = prepareNoteForStateTest(10L);

        NoteResponseDto updatedNote = noteService.toggleNoteArchiveStatus(10L, "sample.jwt.token");

        assertTrue(updatedNote.isArchived());
        verify(noteRepository).save(candidateNote);
    }

    @Test
    void shouldUnarchiveNoteSuccessfully() {
        Note candidateNote = prepareNoteForStateTest(10L);
        candidateNote.setArchived(true);

        NoteResponseDto updatedNote = noteService.toggleNoteArchiveStatus(10L, "sample.jwt.token");

        assertFalse(updatedNote.isArchived());
        verify(noteRepository).save(candidateNote);
    }

    @Test
    void shouldTrashNoteSuccessfully() {
        Note candidateNote = prepareNoteForStateTest(10L);

        NoteResponseDto updatedNote = noteService.toggleNoteTrashStatus(10L, "sample.jwt.token");

        assertTrue(updatedNote.isTrashed());
        verify(noteRepository).save(candidateNote);
    }

    @Test
    void shouldRestoreNoteSuccessfully() {
        Note candidateNote = prepareNoteForStateTest(10L);
        candidateNote.setTrashed(true);

        NoteResponseDto updatedNote = noteService.toggleNoteTrashStatus(10L, "sample.jwt.token");

        assertFalse(updatedNote.isTrashed());
        verify(noteRepository).save(candidateNote);
    }

    @Test
    void shouldThrowExceptionWhenNoteDoesNotExist() {
        User ownerUser = new User();
        ownerUser.setId(1L);
        ownerUser.setEmail("deepanwitha@example.com");

        when(tokenService.validateToken("sample.jwt.token")).thenReturn(true);
        when(tokenService.extractUserEmail("sample.jwt.token")).thenReturn("deepanwitha@example.com");
        when(userRepository.findByEmail("deepanwitha@example.com")).thenReturn(Optional.of(ownerUser));
        when(noteRepository.findById(100L)).thenReturn(Optional.empty());

        assertThrows(
                NoteNotFoundException.class,
                () -> noteService.toggleNotePinStatus(100L, "sample.jwt.token")
        );

        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void shouldRejectModificationOfAnotherUsersNote() {
        User authenticatedUser = new User();
        authenticatedUser.setId(1L);
        authenticatedUser.setEmail("deepanwitha@example.com");

        User otherUser = new User();
        otherUser.setId(2L);
        otherUser.setEmail("other@example.com");

        Note otherUsersNote = new Note();
        otherUsersNote.setId(10L);
        otherUsersNote.setTitle("Private Note");
        otherUsersNote.setUser(otherUser);

        when(tokenService.validateToken("sample.jwt.token")).thenReturn(true);
        when(tokenService.extractUserEmail("sample.jwt.token")).thenReturn("deepanwitha@example.com");
        when(userRepository.findByEmail("deepanwitha@example.com")).thenReturn(Optional.of(authenticatedUser));
        when(noteRepository.findById(10L)).thenReturn(Optional.of(otherUsersNote));

        assertThrows(
                NoteNotFoundException.class,
                () -> noteService.toggleNotePinStatus(10L, "sample.jwt.token")
        );

        verify(noteRepository, never()).save(any(Note.class));
    }

    @Test
    void shouldRejectNoteModificationWithInvalidToken() {
        when(tokenService.validateToken("invalid.jwt")).thenReturn(false);

        assertThrows(
                InvalidCredentialsException.class,
                () -> noteService.toggleNotePinStatus(10L, "invalid.jwt")
        );

        verify(noteRepository, never()).findById(anyLong());
        verify(noteRepository, never()).save(any(Note.class));
    }
}
