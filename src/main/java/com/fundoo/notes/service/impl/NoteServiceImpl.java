package com.fundoo.notes.service.impl;

import com.fundoo.notes.dto.request.NoteRequestDto;
import com.fundoo.notes.dto.response.NoteResponseDto;
import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.exception.InvalidCredentialsException;
import com.fundoo.notes.exception.NoteNotFoundException;
import com.fundoo.notes.repository.NoteRepository;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.NoteService;
import com.fundoo.notes.service.TokenService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Consumer;

/**
 * Default implementation of {@link NoteService} supporting note creation, retrieval,
 * lifecycle flag toggling, ownership enforcement, Spring Cache integration, and logging.
 *
 * @author Deepanwitha
 */
@Service
public class NoteServiceImpl implements NoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NoteServiceImpl.class);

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
    @CacheEvict(value = "notes", allEntries = true)
    public NoteResponseDto createNote(NoteRequestDto noteRequest, String authorizationHeader) {
        LOGGER.info("Starting note creation workflow");

        User authenticatedUser = resolveAuthenticatedUser(authorizationHeader);

        Note newNote = new Note();
        newNote.setTitle(noteRequest.getTitle());
        newNote.setDescription(noteRequest.getDescription());
        newNote.setUser(authenticatedUser);

        Note persistedNote = noteRepository.save(newNote);
        LOGGER.info("Created note with ID {} for user ID {}", persistedNote.getId(), authenticatedUser.getId());

        return convertToNoteResponse(persistedNote);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "notes", key = "#root.target.resolveUserIdFromToken(#p0)")
    public List<NoteResponseDto> fetchUserNotes(String authorizationHeader) {
        LOGGER.info("Fetching notes for authenticated user");

        User authenticatedUser = resolveAuthenticatedUser(authorizationHeader);
        List<Note> ownerNotes = noteRepository.findByUserId(authenticatedUser.getId());

        LOGGER.debug("Retrieved {} notes for user ID {}", ownerNotes.size(), authenticatedUser.getId());

        return ownerNotes.stream()
                .map(this::convertToNoteResponse)
                .toList();
    }

    @Override
    @Transactional
    @CacheEvict(value = "notes", allEntries = true)
    public NoteResponseDto toggleNotePinStatus(Long noteId, String authorizationHeader) {
        return updateNoteLifecycleState(noteId, authorizationHeader, "pin",
                note -> note.setPinned(!note.isPinned()));
    }

    @Override
    @Transactional
    @CacheEvict(value = "notes", allEntries = true)
    public NoteResponseDto toggleNoteArchiveStatus(Long noteId, String authorizationHeader) {
        return updateNoteLifecycleState(noteId, authorizationHeader, "archive",
                note -> note.setArchived(!note.isArchived()));
    }

    @Override
    @Transactional
    @CacheEvict(value = "notes", allEntries = true)
    public NoteResponseDto toggleNoteTrashStatus(Long noteId, String authorizationHeader) {
        return updateNoteLifecycleState(noteId, authorizationHeader, "trash",
                note -> note.setTrashed(!note.isTrashed()));
    }

    /**
     * Resolves the authenticated user's database ID from the supplied authorization header
     * for SpEL cache-key computation.
     *
     * @param authorizationHeader raw or {@code Bearer}-prefixed JWT token
     * @return authenticated user ID
     */
    public Long resolveUserIdFromToken(String authorizationHeader) {
        return resolveAuthenticatedUser(authorizationHeader).getId();
    }

    private NoteResponseDto updateNoteLifecycleState(
            Long noteId,
            String authorizationHeader,
            String stateOperation,
            Consumer<Note> stateUpdater) {

        LOGGER.info("Requested '{}' state toggle for note ID {}", stateOperation, noteId);

        Note ownedNote = findOwnedNote(noteId, authorizationHeader);
        stateUpdater.accept(ownedNote);

        Note persistedNote = noteRepository.save(ownedNote);
        LOGGER.info("Completed '{}' state toggle for note ID {}", stateOperation, noteId);

        return convertToNoteResponse(persistedNote);
    }

    private Note findOwnedNote(Long noteId, String authorizationHeader) {
        User authenticatedUser = resolveAuthenticatedUser(authorizationHeader);

        Note targetNote = noteRepository.findById(noteId)
                .orElseThrow(() -> {
                    LOGGER.warn("Note not found for ID {}", noteId);
                    return new NoteNotFoundException("Note not found");
                });

        // Return the same not-found error to avoid leaking whether a note ID exists for another user.
        if (!targetNote.getUser().getId().equals(authenticatedUser.getId())) {
            LOGGER.warn("Unauthorized access attempt on note ID {} by user ID {}",
                    noteId, authenticatedUser.getId());
            throw new NoteNotFoundException("Note not found");
        }

        return targetNote;
    }

    private User resolveAuthenticatedUser(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            LOGGER.warn("Missing authorization header");
            throw new InvalidCredentialsException("Authorization token is required");
        }

        String jwtToken = authorizationHeader.startsWith("Bearer ")
                ? authorizationHeader.substring(7).trim()
                : authorizationHeader.trim();

        if (!tokenService.validateToken(jwtToken)) {
            LOGGER.warn("Rejected invalid or expired JWT token");
            throw new InvalidCredentialsException("Invalid or expired token");
        }

        String userEmail = tokenService.extractUserEmail(jwtToken);

        User authenticatedUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new InvalidCredentialsException("User associated with token not found"));

        LOGGER.debug("Authenticated request for user ID {}", authenticatedUser.getId());
        return authenticatedUser;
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
