package com.fundoo.notes.service;

import com.fundoo.notes.dto.request.NoteRequestDto;
import com.fundoo.notes.dto.response.NoteResponseDto;

import java.util.List;

/**
 * Business service contract for creating and retrieving authenticated user notes.
 *
 * @author Deepanwitha
 */
public interface NoteService {

    /**
     * Creates a new note owned by the user identified by the supplied JWT header.
     *
     * @param noteRequest         validated note creation payload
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
}
