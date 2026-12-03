package com.fundoo.notes.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * JPA entity representing a user-owned note and its lifecycle flags
 * ({@code pinned}, {@code archived}, {@code trashed}) mapped to the {@code notes} table.
 *
 * @author Deepanwitha
 */
@Entity
@Table(name = "notes")
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;

    private boolean pinned = false;

    private boolean archived = false;

    private boolean trashed = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Default constructor required by JPA. */
    public Note() {
    }

    /**
     * Creates a new active note owned by the specified user.
     *
     * @param noteTitle       concise note title
     * @param noteDescription detailed note content
     * @param ownerUser       the user who owns this note
     */
    public Note(String noteTitle, String noteDescription, User ownerUser) {
        this.title = noteTitle;
        this.description = noteDescription;
        this.user = ownerUser;
        this.pinned = false;
        this.archived = false;
        this.trashed = false;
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

    public User getUser() {
        return user;
    }

    public void setUser(User ownerUser) {
        this.user = ownerUser;
    }
}
