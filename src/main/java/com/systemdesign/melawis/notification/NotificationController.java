package com.systemdesign.melawis.notification;

import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.notification.dto.NotificationResponse;
import com.systemdesign.melawis.notification.dto.UnreadNotificationCountResponse;
import com.systemdesign.melawis.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Notification APIs.
 *
 * Users can only view and update their own notifications.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<NotificationResponse>>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        Page<NotificationResponse> response = notificationService.getMyNotifications(currentUser, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("Notifications retrieved successfully.", response)
        );
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<UnreadNotificationCountResponse>> getUnreadCount(
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        UnreadNotificationCountResponse response = notificationService.getUnreadCount(currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("Unread notification count retrieved successfully.", response)
        );
    }

    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markAsRead(
            @PathVariable Long notificationId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        NotificationResponse response = notificationService.markAsRead(notificationId, currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("Notification marked as read successfully.", response)
        );
    }

    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<Void>> markAllAsRead(
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        notificationService.markAllAsRead(currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("All notifications marked as read successfully.")
        );
    }

    private CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new ForbiddenException("Authentication is required.");
        }

        return currentUser;
    }
}