package com.fundoo.notes.dto.response;

/**
 * Response payload representing a persisted note and its lifecycle flags.
 *
 * @author Deepanwitha
 */
public class NoteResponseDto {

    private Long id;
    private String title;
    private String description;
    private boolean pinned;
    private boolean archived;
    private boolean trashed;

    public NoteResponseDto() {
    }

    public NoteResponseDto(
            Long noteId,
            String noteTitle,
            String noteDescription,
            boolean pinned,
            boolean archived,
            boolean trashed) {
        this.id = noteId;
        this.title = noteTitle;
        this.description = noteDescription;
        this.pinned = pinned;
        this.archived = archived;
        this.trashed = trashed;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long noteId) {
        this.id = noteId;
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

    public boolean isPinned() {
        return pinned;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public boolean isTrashed() {
        return trashed;
    }

    public void setTrashed(boolean trashed) {
        this.trashed = trashed;
    }
}
