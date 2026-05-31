package com.systemdesign.melawis.announcement.dto;

import com.systemdesign.melawis.announcement.AnnouncementCategory;

import java.time.LocalDateTime;

/**
 * Safe response DTO for announcements.
 *
 * This avoids returning User entity directly.
 */
public class AnnouncementResponse {

    private Long id;
    private String title;
    private String content;
    private AnnouncementCategory category;
    private Long postedById;
    private String postedByName;
    private boolean pinned;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AnnouncementResponse() {
    }

    public AnnouncementResponse(
            Long id,
            String title,
            String content,
            AnnouncementCategory category,
            Long postedById,
            String postedByName,
            boolean pinned,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.postedById = postedById;
        this.postedByName = postedByName;
        this.pinned = pinned;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public Long getPostedById() {
        return postedById;
    }

    public String getPostedByName() {
        return postedByName;
    }

    public boolean isPinned() {
        return pinned;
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

    public void setPostedById(Long postedById) {
        this.postedById = postedById;
    }

    public void setPostedByName(String postedByName) {
        this.postedByName = postedByName;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setPinned(boolean pinned) {
        this.pinned = pinned;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}