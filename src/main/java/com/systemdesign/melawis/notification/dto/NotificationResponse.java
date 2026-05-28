package com.systemdesign.melawis.notification.dto;

import com.systemdesign.melawis.notification.NotificationReferenceType;
import com.systemdesign.melawis.notification.NotificationType;

import java.time.LocalDateTime;

/**
 * Safe response DTO for notifications.
 */
public class NotificationResponse {

    private Long id;
    private String message;
    private NotificationType type;
    private Long referenceId;
    private NotificationReferenceType referenceType;
    private boolean read;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;

    public NotificationResponse() {
    }

    public NotificationResponse(
            Long id,
            String message,
            NotificationType type,
            Long referenceId,
            NotificationReferenceType referenceType,
            boolean read,
            LocalDateTime createdAt,
            LocalDateTime readAt
    ) {
        this.id = id;
        this.message = message;
        this.type = type;
        this.referenceId = referenceId;
        this.referenceType = referenceType;
        this.read = read;
        this.createdAt = createdAt;
        this.readAt = readAt;
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public NotificationType getType() {
        return type;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public NotificationReferenceType getReferenceType() {
        return referenceType;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public void setReferenceId(Long referenceId) {
        this.referenceId = referenceId;
    }

    public void setReferenceType(NotificationReferenceType referenceType) {
        this.referenceType = referenceType;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }
}
