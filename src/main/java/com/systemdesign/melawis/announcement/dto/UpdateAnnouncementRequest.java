package com.systemdesign.melawis.announcement.dto;

import com.systemdesign.melawis.announcement.AnnouncementCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by Admin to update an announcement.
 */
public class UpdateAnnouncementRequest {

    @NotBlank(message = "Title is required.")
    @Size(max = 200, message = "Title must not exceed 200 characters.")
    private String title;

    @NotBlank(message = "Content is required.")
    @Size(max = 5000, message = "Content must not exceed 5000 characters.")
    private String content;

    @NotNull(message = "Category is required.")
    private AnnouncementCategory category;

    public UpdateAnnouncementRequest() {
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

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCategory(AnnouncementCategory category) {
        this.category = category;
    }
}