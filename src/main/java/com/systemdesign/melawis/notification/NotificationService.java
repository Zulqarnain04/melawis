package com.systemdesign.melawis.notification;

import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.systemdesign.melawis.notification.dto.NotificationResponse;
import com.systemdesign.melawis.notification.dto.UnreadNotificationCountResponse;
import com.systemdesign.melawis.notification.mapper.NotificationMapper;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRepository;
import com.systemdesign.melawis.user.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for in-app notifications.
 *
 * Security:
 * - Users can only view and update their own notifications.
 * - Notification creation methods are used internally by other services.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final int FAN_OUT_CHUNK_SIZE = 100;

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final NotificationChunkPersister chunkPersister;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            NotificationChunkPersister chunkPersister
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.chunkPersister = chunkPersister;
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getMyNotifications(CustomUserDetails currentUser, int page, int size) {
        ensureAuthenticated(currentUser);

        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending());

        return notificationRepository.findByRecipientId(currentUser.getId(), pageable)
                .map(NotificationMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UnreadNotificationCountResponse getUnreadCount(CustomUserDetails currentUser) {
        ensureAuthenticated(currentUser);

        long unreadCount = notificationRepository.countByRecipientIdAndReadFalse(currentUser.getId());

        return new UnreadNotificationCountResponse(unreadCount);
    }

    @Transactional
    public NotificationResponse markAsRead(Long notificationId, CustomUserDetails currentUser) {
        ensureAuthenticated(currentUser);

        Notification notification = notificationRepository
                .findByIdAndRecipientId(notificationId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));

        notification.markAsRead();

        Notification updatedNotification = notificationRepository.save(notification);

        return NotificationMapper.toResponse(updatedNotification);
    }

    @Transactional
    public void markAllAsRead(CustomUserDetails currentUser) {
        ensureAuthenticated(currentUser);

        List<Notification> unreadNotifications =
                notificationRepository.findByRecipientIdAndReadFalse(currentUser.getId());

        unreadNotifications.forEach(Notification::markAsRead);

        notificationRepository.saveAll(unreadNotifications);
    }

    /**
     * Creates one notification for a specific user.
     * This method is meant to be called by other backend services.
     */
    @Transactional
    public void createNotificationForUser(
            Long recipientUserId,
            String message,
            NotificationType type,
            Long referenceId,
            NotificationReferenceType referenceType
    ) {
        if (recipientUserId == null) {
            throw new BadRequestException("Recipient user ID is required for notification.");
        }

        User recipient = userRepository.findById(recipientUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification recipient not found."));

        if (recipient.getAccountStatus() != AccountStatus.ACTIVE) {
            return;
        }

        Notification notification = new Notification(
                recipient,
                trimMessage(message),
                type,
                referenceId,
                referenceType
        );

        notificationRepository.save(notification);
    }

    /**
     * Creates notifications for all active users except the sender.
     * Useful for announcements and house rules.
     */
    public void createNotificationForAllActiveUsersExcept(
            Long excludedUserId,
            String message,
            NotificationType type,
            Long referenceId,
            NotificationReferenceType referenceType
    ) {
        List<User> recipients = userRepository.findByAccountStatus(AccountStatus.ACTIVE)
                .stream()
                .filter(user -> excludedUserId == null || !user.getId().equals(excludedUserId))
                .toList();

        fanOut(recipients, message, type, referenceId, referenceType);
    }

    /**
     * Creates notifications for active users with a specific role.
     * Useful for notifying Admins or Maintenance Staff.
     */
    public void createNotificationForActiveUsersByRole(
            UserRole role,
            String message,
            NotificationType type,
            Long referenceId,
            NotificationReferenceType referenceType
    ) {
        if (role == null) {
            throw new BadRequestException("User role is required for notification.");
        }

        List<User> recipients = userRepository.findByRoleAndAccountStatus(role, AccountStatus.ACTIVE);

        fanOut(recipients, message, type, referenceId, referenceType);
    }

    private void fanOut(
            List<User> recipients,
            String message,
            NotificationType type,
            Long referenceId,
            NotificationReferenceType referenceType
    ) {
        if (recipients.isEmpty()) {
            return;
        }

        String trimmedMessage = trimMessage(message);

        List<Notification> buffer = new ArrayList<>(Math.min(FAN_OUT_CHUNK_SIZE, recipients.size()));
        for (User user : recipients) {
            buffer.add(new Notification(user, trimmedMessage, type, referenceId, referenceType));
            if (buffer.size() == FAN_OUT_CHUNK_SIZE) {
                chunkPersister.persistChunk(buffer);
                buffer = new ArrayList<>(FAN_OUT_CHUNK_SIZE);
            }
        }
        if (!buffer.isEmpty()) {
            chunkPersister.persistChunk(buffer);
        }
    }

    @Transactional
    public void broadcastToAllActiveUsers(
            String title,
            String message,
            NotificationType type,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);
        String combinedMessage = title + ": " + message;
        createNotificationForAllActiveUsersExcept(null, combinedMessage, type, null, NotificationReferenceType.NONE);
        log.info("[SECURITY] Broadcast notification sent by adminId={} title='{}'", currentUser.getId(), title);
    }

    private void ensureAdmin(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Only admin users can perform this action.");
        }
    }

    private void ensureAuthenticated(CustomUserDetails currentUser) {
        if (currentUser == null) {
            throw new ForbiddenException("Authentication is required.");
        }
    }

    private String trimMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new BadRequestException("Notification message is required.");
        }

        String trimmedMessage = message.trim();

        if (trimmedMessage.length() > 500) {
            return trimmedMessage.substring(0, 500);
        }

        return trimmedMessage;
    }
}