package com.systemdesign.melawis.announcement;

import com.systemdesign.melawis.user.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Entity for the announcements table.
 *
 * Important:
 * - This entity is not returned directly in API responses.
 * - AnnouncementResponse DTO will be used instead.
 * - Delete is handled using soft delete through the deleted field.
 */
@Entity
@Table(name = "announcements")
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "announcement_id")
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private AnnouncementCategory category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "posted_by", nullable = false)
    private User postedBy;

    @Column(name = "pinned", nullable = false)
    private boolean pinned = false;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Announcement() {
    }

    public Announcement(
            String title,
            String content,
            AnnouncementCategory category,
            User postedBy
    ) {
        this.title = title;
        this.content = content;
        this.category = category;
        this.postedBy = postedBy;
    }

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        this.deleted = false;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public AnnouncementCategory getCategory() {
        return category;
    }

    public User getPostedBy() {
        return postedBy;
    }

    public boolean isPinned() {
        return pinned;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCategory(AnnouncementCategory category) {
        this.category = category;
    }

    public void setPostedBy(User postedBy) {
        this.postedBy = postedBy;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}