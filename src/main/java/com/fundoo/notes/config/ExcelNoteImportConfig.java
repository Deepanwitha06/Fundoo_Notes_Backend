package com.fundoo.notes.config;

import com.fundoo.notes.dto.request.NoteExcelRow;
import com.fundoo.notes.entity.Note;
import com.fundoo.notes.entity.User;
import com.fundoo.notes.repository.NoteRepository;
import com.fundoo.notes.repository.UserRepository;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.File;
import java.util.Iterator;

/**
 * Configures the Spring Batch job responsible for parsing {@code .xlsx} spreadsheets
 * via Apache POI and bulk-persisting imported notes into the database.
 *
 * @author Deepanwitha
 */
@Configuration
public class ExcelNoteImportConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(ExcelNoteImportConfig.class);
    private static final int MAX_NOTE_TITLE_LENGTH = 255;

    @Bean
    @StepScope
    public ItemReader<NoteExcelRow> excelNoteReader(
            @Value("#{jobParameters['filePath']}") String excelFilePath) throws Exception {

        Workbook workbook = WorkbookFactory.create(new File(excelFilePath));
        Sheet primarySheet = workbook.getSheetAt(0);
        Iterator<Row> rowIterator = primarySheet.iterator();
        DataFormatter cellFormatter = new DataFormatter();

        // Skip the header row before streaming data records.
        if (rowIterator.hasNext()) {
            rowIterator.next();
        }

        return () -> {
            try {
                while (rowIterator.hasNext()) {
                    Row currentRow = rowIterator.next();
                    if (currentRow == null) {
                        continue;
                    }

                    String noteTitle = cellFormatter.formatCellValue(currentRow.getCell(0)).trim();
                    String noteDescription = cellFormatter.formatCellValue(currentRow.getCell(1)).trim();

                    if (noteTitle.isEmpty() && noteDescription.isEmpty()) {
                        continue;
                    }

                    return new NoteExcelRow(noteTitle, noteDescription);
                }
                workbook.close();
                return null;
            } catch (Exception readException) {
                workbook.close();
                throw readException;
            }
        };
    }

    @Bean
    @StepScope
    public ItemProcessor<NoteExcelRow, Note> excelNoteProcessor(
            UserRepository userRepository,
            @Value("#{jobParameters['userId']}") Long ownerUserId) {

        User ownerUser = userRepository.findById(ownerUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return excelRow -> {
            if (excelRow.title() == null || excelRow.title().isBlank()) {
                LOGGER.warn("Skipping Excel row: title is missing");
                return null;
            }

            if (excelRow.title().length() > MAX_NOTE_TITLE_LENGTH) {
                LOGGER.warn("Skipping Excel row: title exceeds {} characters", MAX_NOTE_TITLE_LENGTH);
                return null;
            }

            return new Note(excelRow.title().trim(), excelRow.description(), ownerUser);
        };
    }

    @Bean
    public ItemWriter<Note> excelNoteWriter(NoteRepository noteRepository) {
        return noteChunk -> {
            noteRepository.saveAll(noteChunk.getItems());
            LOGGER.info("Successfully imported {} notes from Excel", noteChunk.size());
        };
    }

    @Bean
    public Step excelNoteImportStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ItemReader<NoteExcelRow> excelNoteReader,
            ItemProcessor<NoteExcelRow, Note> excelNoteProcessor,
            ItemWriter<Note> excelNoteWriter) {

        return new StepBuilder("excelNoteImportStep", jobRepository)
                .<NoteExcelRow, Note>chunk(20, transactionManager)
                .reader(excelNoteReader)
                .processor(excelNoteProcessor)
                .writer(excelNoteWriter)
                .build();
    }

    @Bean
    public Job excelNoteImportJob(
            JobRepository jobRepository,
            Step excelNoteImportStep) {

        return new JobBuilder("excelNoteImportJob", jobRepository)
                .start(excelNoteImportStep)
                .build();
    }
}
