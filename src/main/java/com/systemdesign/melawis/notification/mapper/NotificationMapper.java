package com.systemdesign.melawis.notification.mapper;

import com.systemdesign.melawis.notification.Notification;
import com.systemdesign.melawis.notification.dto.NotificationResponse;

/**
 * Converts Notification entity to NotificationResponse DTO.
 */
public class NotificationMapper {

    private NotificationMapper() {
        // Utility class. No object creation needed.
    }

    public static NotificationResponse toResponse(Notification notification) {
        if (notification == null) {
            return null;
        }

        return new NotificationResponse(
                notification.getId(),
                notification.getMessage(),
                notification.getType(),
                notification.getReferenceId(),
                notification.getReferenceType(),
                notification.isRead(),
                notification.getCreatedAt(),
                notification.getReadAt()
        );
    }
}