package com.fundoo.notes.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.support.ListItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

/**
 * Configures the demonstration Spring Batch chunk-oriented {@code noteProcessingJob}.
 *
 * @author Deepanwitha
 */
@Configuration
public class BatchConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(BatchConfig.class);

    @Bean
    public ItemReader<String> sampleNoteItemReader() {
        return new ListItemReader<>(List.of(
                "Fundoo Notes",
                "Spring Boot",
                "Spring Batch",
                "Redis Cache",
                "RabbitMQ Messaging"
        ));
    }

    @Bean
    public ItemProcessor<String, String> uppercaseNoteItemProcessor() {
        return item -> {
            LOGGER.info("Processing batch record: {}", item);
            return item.toUpperCase();
        };
    }

    @Bean
    public ItemWriter<String> loggingNoteItemWriter() {
        return chunk -> {
            for (String processedItem : chunk.getItems()) {
                LOGGER.info("Writing processed batch record: {}", processedItem);
            }
        };
    }

    @Bean
    public Step noteProcessingStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ItemReader<String> sampleNoteItemReader,
            ItemProcessor<String, String> uppercaseNoteItemProcessor,
            ItemWriter<String> loggingNoteItemWriter) {

        return new StepBuilder("noteProcessingStep", jobRepository)
                .<String, String>chunk(2, transactionManager)
                .reader(sampleNoteItemReader)
                .processor(uppercaseNoteItemProcessor)
                .writer(loggingNoteItemWriter)
                .build();
    }

    @Bean
    public Job noteProcessingJob(
            JobRepository jobRepository,
            Step noteProcessingStep) {

        return new JobBuilder("noteProcessingJob", jobRepository)
                .start(noteProcessingStep)
                .build();
    }
}
