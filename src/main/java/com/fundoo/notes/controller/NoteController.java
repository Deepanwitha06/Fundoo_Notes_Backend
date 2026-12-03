package com.fundoo.notes.controller;

import com.fundoo.notes.dto.request.NoteRequestDto;
import com.fundoo.notes.dto.response.NoteResponseDto;
import com.fundoo.notes.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing note CRUD and lifecycle toggle endpoints under {@code /api/notes}.
 *
 * @author Deepanwitha
 */
@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping
    public ResponseEntity<NoteResponseDto> createNote(
            @Valid @RequestBody NoteRequestDto noteRequest,
            @RequestHeader("Authorization") String authorizationHeader) {

        NoteResponseDto createdNote = noteService.createNote(noteRequest, authorizationHeader);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdNote);
    }

    @GetMapping
    public ResponseEntity<List<NoteResponseDto>> fetchAllNotes(
            @RequestHeader("Authorization") String authorizationHeader) {

        List<NoteResponseDto> userNotes = noteService.fetchUserNotes(authorizationHeader);
        return ResponseEntity.ok(userNotes);
    }

    @PatchMapping("/{noteId}/pin")
    public ResponseEntity<NoteResponseDto> togglePinStatus(
            @PathVariable("noteId") Long noteId,
            @RequestHeader("Authorization") String authorizationHeader) {

        NoteResponseDto updatedNote = noteService.toggleNotePinStatus(noteId, authorizationHeader);
        return ResponseEntity.ok(updatedNote);
    }

    @PatchMapping("/{noteId}/archive")
    public ResponseEntity<NoteResponseDto> toggleArchiveStatus(
            @PathVariable("noteId") Long noteId,
            @RequestHeader("Authorization") String authorizationHeader) {

        NoteResponseDto updatedNote = noteService.toggleNoteArchiveStatus(noteId, authorizationHeader);
        return ResponseEntity.ok(updatedNote);
    }

    @PatchMapping("/{noteId}/trash")
    public ResponseEntity<NoteResponseDto> toggleTrashStatus(
            @PathVariable("noteId") Long noteId,
            @RequestHeader("Authorization") String authorizationHeader) {

        NoteResponseDto updatedNote = noteService.toggleNoteTrashStatus(noteId, authorizationHeader);
        return ResponseEntity.ok(updatedNote);
    }
}
