package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.NoteRequestDto;
import com.fundoo.notes.dto.response.NoteResponseDto;
import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.exception.InvalidCredentialsException;
import com.fundoo.notes.repository.NoteRepository;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.NoteService;
import com.fundoo.notes.service.TokenService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Default implementation of {@link NoteService} authenticating requests via JWT
 * and persisting notes via {@link NoteRepository}.
 *
 * @author Deepanwitha
 */
@Service
public class NoteServiceImpl implements NoteService {

    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final TokenService tokenService;

    public NoteServiceImpl(
            NoteRepository noteRepository,
            UserRepository userRepository,
            TokenService tokenService) {
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
    }

    @Override
    @Transactional
    public NoteResponseDto createNote(NoteRequestDto noteRequest, String authorizationHeader) {
        User authenticatedUser = resolveAuthenticatedUser(authorizationHeader);

        Note newNote = new Note();
        newNote.setTitle(noteRequest.getTitle());
        newNote.setDescription(noteRequest.getDescription());
        newNote.setUser(authenticatedUser);

        Note persistedNote = noteRepository.save(newNote);
        return convertToNoteResponse(persistedNote);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoteResponseDto> fetchUserNotes(String authorizationHeader) {
        User authenticatedUser = resolveAuthenticatedUser(authorizationHeader);

        return noteRepository.findByUserId(authenticatedUser.getId())
                .stream()
                .map(this::convertToNoteResponse)
                .toList();
    }

    private User resolveAuthenticatedUser(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new InvalidCredentialsException("Authorization token is required");
        }

        String jwtToken = authorizationHeader.startsWith("Bearer ")
                ? authorizationHeader.substring(7).trim()
                : authorizationHeader.trim();

        if (!tokenService.validateToken(jwtToken)) {
            throw new InvalidCredentialsException("Invalid or expired token");
        }

        String userEmail = tokenService.extractUserEmail(jwtToken);

        return userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new InvalidCredentialsException("User associated with token not found"));
    }

    private NoteResponseDto convertToNoteResponse(Note note) {
        return new NoteResponseDto(
                note.getId(),
                note.getTitle(),
                note.getDescription(),
                note.isPinned(),
                note.isArchived(),
                note.isTrashed()
        );
    }
}
