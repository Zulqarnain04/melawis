package com.systemdesign.melawis.houserule.dto;

import java.time.LocalDateTime;

/**
 * Safe response DTO for house rules.
 *
 * This avoids returning User entity directly.
 */
public class HouseRuleResponse {

    private Long id;
    private String title;
    private String content;
    private Long postedById;
    private String postedByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public HouseRuleResponse() {
    }

    public HouseRuleResponse(
            Long id,
            String title,
            String content,
            Long postedById,
            String postedByName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.postedById = postedById;
        this.postedByName = postedByName;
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

    public Long getPostedById() {
        return postedById;
    }

    public String getPostedByName() {
        return postedByName;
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

    public void setPostedById(Long postedById) {
        this.postedById = postedById;
    }

    public void setPostedByName(String postedByName) {
        this.postedByName = postedByName;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}