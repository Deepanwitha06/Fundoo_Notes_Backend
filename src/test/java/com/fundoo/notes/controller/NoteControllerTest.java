package com.fundoo.notes.controller;

import com.fundoo.notes.dto.request.NoteRequestDto;
import com.fundoo.notes.dto.response.NoteResponseDto;
import com.fundoo.notes.service.NoteService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NoteController} covering creation, listing,
 * and lifecycle state toggling endpoints.
 *
 * @author Deepanwitha
 */
@ExtendWith(MockitoExtension.class)
class NoteControllerTest {

    @Mock
    private NoteService noteService;

    @InjectMocks
    private NoteController noteController;

    @Test
    void shouldReturnCreatedWhenNoteIsCreated() {
        NoteRequestDto noteRequest = new NoteRequestDto();
        noteRequest.setTitle("Java Notes");
        noteRequest.setDescription("Spring Boot concepts");

        NoteResponseDto expectedResponse = mock(NoteResponseDto.class);
        when(noteService.createNote(noteRequest, "Bearer sample.jwt.token"))
                .thenReturn(expectedResponse);

        ResponseEntity<NoteResponseDto> responseEntity =
                noteController.createNote(noteRequest, "Bearer sample.jwt.token");

        assertEquals(HttpStatus.CREATED, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertSame(expectedResponse, responseEntity.getBody());
        verify(noteService).createNote(noteRequest, "Bearer sample.jwt.token");
    }

    @Test
    void shouldReturnOkWhenNotesAreFetched() {
        NoteResponseDto expectedNote = mock(NoteResponseDto.class);
        when(noteService.fetchUserNotes("Bearer sample.jwt.token"))
                .thenReturn(List.of(expectedNote));

        ResponseEntity<List<NoteResponseDto>> responseEntity =
                noteController.fetchAllNotes("Bearer sample.jwt.token");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertEquals(1, responseEntity.getBody().size());
        verify(noteService).fetchUserNotes("Bearer sample.jwt.token");
    }

    @Test
    void shouldReturnOkWhenNoNotesAreAvailable() {
        when(noteService.fetchUserNotes("Bearer sample.jwt.token"))
                .thenReturn(List.of());

        ResponseEntity<List<NoteResponseDto>> responseEntity =
                noteController.fetchAllNotes("Bearer sample.jwt.token");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertNotNull(responseEntity.getBody());
        assertTrue(responseEntity.getBody().isEmpty());
    }

    @Test
    void shouldReturnOkWhenNoteIsPinned() {
        NoteResponseDto expectedResponse = mock(NoteResponseDto.class);
        when(noteService.toggleNotePinStatus(10L, "Bearer sample.jwt.token"))
                .thenReturn(expectedResponse);

        ResponseEntity<NoteResponseDto> responseEntity =
                noteController.togglePinStatus(10L, "Bearer sample.jwt.token");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertSame(expectedResponse, responseEntity.getBody());
        verify(noteService).toggleNotePinStatus(10L, "Bearer sample.jwt.token");
    }

    @Test
    void shouldReturnOkWhenNoteIsArchived() {
        NoteResponseDto expectedResponse = mock(NoteResponseDto.class);
        when(noteService.toggleNoteArchiveStatus(10L, "Bearer sample.jwt.token"))
                .thenReturn(expectedResponse);

        ResponseEntity<NoteResponseDto> responseEntity =
                noteController.toggleArchiveStatus(10L, "Bearer sample.jwt.token");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertSame(expectedResponse, responseEntity.getBody());
        verify(noteService).toggleNoteArchiveStatus(10L, "Bearer sample.jwt.token");
    }

    @Test
    void shouldReturnOkWhenNoteIsMovedToTrash() {
        NoteResponseDto expectedResponse = mock(NoteResponseDto.class);
        when(noteService.toggleNoteTrashStatus(10L, "Bearer sample.jwt.token"))
                .thenReturn(expectedResponse);

        ResponseEntity<NoteResponseDto> responseEntity =
                noteController.toggleTrashStatus(10L, "Bearer sample.jwt.token");

        assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
        assertSame(expectedResponse, responseEntity.getBody());
        verify(noteService).toggleNoteTrashStatus(10L, "Bearer sample.jwt.token");
    }
}
