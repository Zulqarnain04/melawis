package com.systemdesign.melawis.notification;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Persists notification chunks in independent transactions so a large fan-out
 * (e.g. an announcement to thousands of residents) does not hold the caller's
 * write transaction open and risk timeouts. Splitting this off lets Spring's
 * proxy honour {@link Propagation#REQUIRES_NEW}.
 */
@Component
public class NotificationChunkPersister {

    private final NotificationRepository notificationRepository;

    public NotificationChunkPersister(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void persistChunk(List<Notification> chunk) {
        notificationRepository.saveAll(chunk);
    }
}
