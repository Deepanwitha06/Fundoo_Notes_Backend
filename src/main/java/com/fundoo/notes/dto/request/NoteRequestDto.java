package com.fundoo.notes.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request payload capturing note title and optional description for note creation.
 *
 * @author Deepanwitha
 */
public class NoteRequestDto {

    @NotBlank(message = "Note title is required")
    private String title;

    private String description;

    public NoteRequestDto() {
    }

    public NoteRequestDto(String noteTitle, String noteDescription) {
        this.title = noteTitle;
        this.description = noteDescription;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String noteTitle) {
        this.title = noteTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String noteDescription) {
        this.description = noteDescription;
    }
}
