package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.NoteRequestDto;
import com.fundoo.notes.dto.response.NoteResponseDto;

import java.util.List;

/**
 * Business service contract for creating, retrieving, and toggling lifecycle states
 * of authenticated user notes.
 *
 * @author Deepanwitha
 */
public interface NoteService {

    /**
     * Creates a new note owned by the authenticated user.
     *
     * @param noteRequest         validated note payload
     * @param authorizationHeader raw or {@code Bearer}-prefixed JWT token
     * @return created note representation
     */
    NoteResponseDto createNote(NoteRequestDto noteRequest, String authorizationHeader);

    /**
     * Fetches all notes belonging to the authenticated user.
     *
     * @param authorizationHeader raw or {@code Bearer}-prefixed JWT token
     * @return list of user-owned notes
     */
    List<NoteResponseDto> fetchUserNotes(String authorizationHeader);

    /**
     * Toggles the pinned status of a user-owned note.
     *
     * @param noteId              target note identifier
     * @param authorizationHeader raw or {@code Bearer}-prefixed JWT token
     * @return updated note representation
     */
    NoteResponseDto toggleNotePinStatus(Long noteId, String authorizationHeader);

    /**
     * Toggles the archived status of a user-owned note.
     *
     * @param noteId              target note identifier
     * @param authorizationHeader raw or {@code Bearer}-prefixed JWT token
     * @return updated note representation
     */
    NoteResponseDto toggleNoteArchiveStatus(Long noteId, String authorizationHeader);

    /**
     * Toggles the trashed status of a user-owned note.
     *
     * @param noteId              target note identifier
     * @param authorizationHeader raw or {@code Bearer}-prefixed JWT token
     * @return updated note representation
     */
    NoteResponseDto toggleNoteTrashStatus(Long noteId, String authorizationHeader);
}
