package com.fundoo.notes.controller;

import com.fundoo.notes.dto.request.ReminderRequestDto;
import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.event.ReminderEvent;
import com.fundoo.notes.repository.NoteRepository;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.ReminderEventPublisher;
import com.fundoo.notes.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller accepting reminder scheduling requests and dispatching
 * asynchronous {@link ReminderEvent} messages via RabbitMQ.
 *
 * @author Deepanwitha
 */
@RestController
@RequestMapping("/api/reminders")
public class ReminderController {

    private final ReminderEventPublisher reminderEventPublisher;
    private final NoteRepository noteRepository;
    private final UserRepository userRepository;
    private final TokenService tokenService;

    public ReminderController(
            ReminderEventPublisher reminderEventPublisher,
            NoteRepository noteRepository,
            UserRepository userRepository,
            TokenService tokenService) {
        this.reminderEventPublisher = reminderEventPublisher;
        this.noteRepository = noteRepository;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> scheduleReminder(
            @Valid @RequestBody ReminderRequestDto reminderRequest,
            @RequestHeader("Authorization") String authorizationHeader) {

        String jwtToken = extractBearerToken(authorizationHeader);
        String userEmail = tokenService.extractUserEmail(jwtToken);

        User authenticatedUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Note targetNote = noteRepository.findById(reminderRequest.getNoteId())
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));

        if (!targetNote.getUser().getId().equals(authenticatedUser.getId())) {
            throw new IllegalArgumentException("You cannot set reminder for this note");
        }

        ReminderEvent reminderEvent = new ReminderEvent(
                authenticatedUser.getId(),
                targetNote.getId(),
                authenticatedUser.getEmail(),
                targetNote.getTitle(),
                reminderRequest.getReminderTime()
        );

        reminderEventPublisher.publishReminderEvent(reminderEvent);

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("message", "Reminder event published successfully"));
    }

    private String extractBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Invalid authorization header");
        }
        return authorizationHeader.substring(7).trim();
    }
}
