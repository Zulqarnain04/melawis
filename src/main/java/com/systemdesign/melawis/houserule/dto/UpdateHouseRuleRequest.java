package com.systemdesign.melawis.houserule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by Admin to update a house rule.
 */
public class UpdateHouseRuleRequest {

    @NotBlank(message = "Title is required.")
    @Size(max = 200, message = "Title must not exceed 200 characters.")
    private String title;

    @NotBlank(message = "Content is required.")
    @Size(max = 5000, message = "Content must not exceed 5000 characters.")
    private String content;

    public UpdateHouseRuleRequest() {
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }
}