package com.fundoo.notes.controller;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller exposing an endpoint to trigger the demonstration Spring Batch job.
 *
 * @author Deepanwitha
 */
@RestController
@RequestMapping("/api/batch")
public class BatchJobController {

    private final JobLauncher jobLauncher;
    private final Job noteProcessingJob;

    public BatchJobController(
            JobLauncher jobLauncher,
            @Qualifier("noteProcessingJob") Job noteProcessingJob) {
        this.jobLauncher = jobLauncher;
        this.noteProcessingJob = noteProcessingJob;
    }

    @PostMapping("/run")
    public ResponseEntity<Map<String, Object>> triggerNoteProcessingJob() throws Exception {
        JobExecution jobExecution = jobLauncher.run(
                noteProcessingJob,
                new JobParametersBuilder()
                        .addLong("run.id", System.currentTimeMillis())
                        .toJobParameters()
        );

        return ResponseEntity.ok(Map.of(
                "jobName", jobExecution.getJobInstance().getJobName(),
                "executionId", jobExecution.getId(),
                "status", jobExecution.getStatus().toString()
        ));
    }
}
