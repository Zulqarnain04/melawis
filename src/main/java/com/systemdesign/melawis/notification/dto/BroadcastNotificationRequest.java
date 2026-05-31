package com.systemdesign.melawis.notification.dto;

import com.systemdesign.melawis.notification.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class BroadcastNotificationRequest {

    @NotBlank(message = "Title is required.")
    @Size(max = 200, message = "Title must not exceed 200 characters.")
    private String title;

    @NotBlank(message = "Message is required.")
    @Size(max = 1000, message = "Message must not exceed 1000 characters.")
    private String message;

    @NotNull(message = "Notification type is required.")
    private NotificationType type;

    public BroadcastNotificationRequest() {
    }

    public BroadcastNotificationRequest(String title, String message, NotificationType type) {
        this.title = title;
        this.message = message;
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }
}
