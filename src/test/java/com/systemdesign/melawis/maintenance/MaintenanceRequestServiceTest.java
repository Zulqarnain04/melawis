package com.systemdesign.melawis.maintenance;

import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.maintenance.dto.AssignMaintenanceRequest;
import com.systemdesign.melawis.maintenance.dto.UpdateMaintenanceStatusRequest;
import com.systemdesign.melawis.notification.NotificationReferenceType;
import com.systemdesign.melawis.notification.NotificationService;
import com.systemdesign.melawis.notification.NotificationType;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRepository;
import com.systemdesign.melawis.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * Covers:
 *  - the new state machine ({@code ALLOWED_TRANSITIONS});
 *  - the previous-assignee notification on reassignment.
 */
class MaintenanceRequestServiceTest {

    private MaintenanceRequestRepository requestRepository;
    private UserRepository userRepository;
    private NotificationService notificationService;
    private MaintenanceRequestService service;

    private User admin;
    private CustomUserDetails adminDetails;
    private User resident;
    private User staffA;
    private User staffB;

    @BeforeEach
    void setUp() {
        requestRepository = mock(MaintenanceRequestRepository.class);
        userRepository = mock(UserRepository.class);
        notificationService = mock(NotificationService.class);
        service = new MaintenanceRequestService(requestRepository, userRepository, notificationService);

        admin = user(1L, "Admin", UserRole.ADMIN);
        adminDetails = new CustomUserDetails(admin);
        resident = user(2L, "Resident", UserRole.RESIDENT);
        staffA = user(10L, "Staff A", UserRole.MAINTENANCE);
        staffB = user(11L, "Staff B", UserRole.MAINTENANCE);
    }

    @Test
    void updateStatus_rejectsInvalidTransition() {
        MaintenanceRequest req = pendingRequestAssignedTo(staffA);
        req.setStatus(MaintenanceStatus.RESOLVED);
        given(requestRepository.findByIdAndDeletedFalse(99L)).willReturn(Optional.of(req));

        UpdateMaintenanceStatusRequest body = new UpdateMaintenanceStatusRequest();
        body.setStatus(MaintenanceStatus.IN_PROGRESS);

        assertThatThrownBy(() -> service.updateStatus(99L, body, adminDetails))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("transition");
    }

    @Test
    void updateStatus_allowsInProgressToResolved() {
        MaintenanceRequest req = pendingRequestAssignedTo(staffA);
        req.setStatus(MaintenanceStatus.IN_PROGRESS);
        given(requestRepository.findByIdAndDeletedFalse(99L)).willReturn(Optional.of(req));
        given(requestRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

        UpdateMaintenanceStatusRequest body = new UpdateMaintenanceStatusRequest();
        body.setStatus(MaintenanceStatus.RESOLVED);

        service.updateStatus(99L, body, adminDetails);

        assertThat(req.getStatus()).isEqualTo(MaintenanceStatus.RESOLVED);
    }

    @Test
    void assignRequest_notifiesPreviousAssigneeOnReassign() {
        MaintenanceRequest req = pendingRequestAssignedTo(staffA);
        req.setStatus(MaintenanceStatus.ASSIGNED);
        given(requestRepository.findByIdAndDeletedFalse(99L)).willReturn(Optional.of(req));
        given(requestRepository.save(any())).willAnswer(inv -> inv.getArgument(0));
        given(userRepository.findById(staffB.getId())).willReturn(Optional.of(staffB));

        AssignMaintenanceRequest body = new AssignMaintenanceRequest();
        body.setAssignedToUserId(staffB.getId());

        service.assignRequest(99L, body, adminDetails);

        // New assignee gets a notification.
        verify(notificationService).createNotificationForUser(
                eq(staffB.getId()),
                contains("assigned to you"),
                eq(NotificationType.MAINTENANCE),
                any(),
                eq(NotificationReferenceType.MAINTENANCE_REQUEST)
        );
        // Old assignee also gets one.
        verify(notificationService).createNotificationForUser(
                eq(staffA.getId()),
                contains("reassigned"),
                eq(NotificationType.MAINTENANCE),
                any(),
                eq(NotificationReferenceType.MAINTENANCE_REQUEST)
        );
    }

    @Test
    void assignRequest_doesNotNotifyWhenAssigningForFirstTime() {
        MaintenanceRequest req = pendingRequestAssignedTo(null);
        given(requestRepository.findByIdAndDeletedFalse(99L)).willReturn(Optional.of(req));
        given(requestRepository.save(any())).willAnswer(inv -> inv.getArgument(0));
        given(userRepository.findById(staffA.getId())).willReturn(Optional.of(staffA));

        AssignMaintenanceRequest body = new AssignMaintenanceRequest();
        body.setAssignedToUserId(staffA.getId());

        service.assignRequest(99L, body, adminDetails);

        // Only the new-assignee notification. No "reassigned" notification.
        verify(notificationService).createNotificationForUser(
                eq(staffA.getId()), contains("assigned to you"), any(), any(), any());
    }

    private MaintenanceRequest pendingRequestAssignedTo(User assignee) {
        MaintenanceRequest req = new MaintenanceRequest(
                resident, "Broken tap", "drips constantly", "Unit A-01", MaintenancePriority.MEDIUM);
        req.setId(99L);
        req.setAssignedTo(assignee);
        return req;
    }

    private User user(Long id, String name, UserRole role) {
        User u = new User(name, name.toLowerCase().replace(" ", "") + "@example.com",
                "hash", role, null, null, AccountStatus.ACTIVE);
        u.setId(id);
        return u;
    }
}
