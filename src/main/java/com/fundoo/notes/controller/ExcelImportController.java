package com.fundoo.notes.controller;

import com.fundoo.notes.entity.User;
import com.fundoo.notes.repository.UserRepository;
import com.fundoo.notes.service.TokenService;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;

/**
 * REST controller handling multipart {@code .xlsx} file uploads and launching
 * the Spring Batch note-import job on behalf of the authenticated user.
 *
 * @author Deepanwitha
 */
@RestController
@RequestMapping("/api/batch")
public class ExcelImportController {

    private final JobLauncher jobLauncher;
    private final Job excelNoteImportJob;
    private final TokenService tokenService;
    private final UserRepository userRepository;

    public ExcelImportController(
            JobLauncher jobLauncher,
            @Qualifier("excelNoteImportJob") Job excelNoteImportJob,
            TokenService tokenService,
            UserRepository userRepository) {
        this.jobLauncher = jobLauncher;
        this.excelNoteImportJob = excelNoteImportJob;
        this.tokenService = tokenService;
        this.userRepository = userRepository;
    }

    @PostMapping("/import/notes")
    public ResponseEntity<Map<String, Object>> importNotesFromExcel(
            @RequestHeader("Authorization") String authorizationHeader,
            @RequestParam("file") MultipartFile uploadedFile) throws Exception {

        String bearerToken = extractValidBearerToken(authorizationHeader);
        if (bearerToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid or expired authorization token"));
        }

        String userEmail = tokenService.extractUserEmail(bearerToken);
        User authenticatedUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String validationError = validateExcelUpload(uploadedFile);
        if (validationError != null) {
            return ResponseEntity.badRequest().body(Map.of("message", validationError));
        }

        Path temporaryWorkbookPath = Files.createTempFile("fundoo-notes-import-", ".xlsx");

        try {
            uploadedFile.transferTo(temporaryWorkbookPath);

            JobExecution jobExecution = jobLauncher.run(
                    excelNoteImportJob,
                    new JobParametersBuilder()
                            .addString("filePath", temporaryWorkbookPath.toAbsolutePath().toString())
                            .addLong("userId", authenticatedUser.getId())
                            .addLong("run.id", System.currentTimeMillis())
                            .toJobParameters()
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Excel import job executed",
                    "jobName", jobExecution.getJobInstance().getJobName(),
                    "executionId", jobExecution.getId(),
                    "status", jobExecution.getStatus().toString()
            ));
        } finally {
            Files.deleteIfExists(temporaryWorkbookPath);
        }
    }

    private String extractValidBearerToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            return null;
        }
        String candidateToken = authorizationHeader.substring(7).trim();
        return tokenService.validateToken(candidateToken) ? candidateToken : null;
    }

    private String validateExcelUpload(MultipartFile uploadedFile) {
        if (uploadedFile == null || uploadedFile.isEmpty()) {
            return "Please upload an Excel file";
        }
        String originalFilename = uploadedFile.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            return "Only .xlsx files are supported";
        }
        return null;
    }
}
