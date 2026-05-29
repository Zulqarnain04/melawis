package com.systemdesign.melawis.maintenance;

import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.exception.ResourceNotFoundException;
import com.systemdesign.melawis.maintenance.dto.AssignMaintenanceRequest;
import com.systemdesign.melawis.maintenance.dto.CreateMaintenanceRequest;
import com.systemdesign.melawis.maintenance.dto.MaintenanceRequestResponse;
import com.systemdesign.melawis.maintenance.dto.UpdateMaintenanceStatusRequest;
import com.systemdesign.melawis.maintenance.mapper.MaintenanceRequestMapper;
import com.systemdesign.melawis.notification.NotificationReferenceType;
import com.systemdesign.melawis.notification.NotificationService;
import com.systemdesign.melawis.notification.NotificationType;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRepository;
import com.systemdesign.melawis.user.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;

/**
 * Business logic for maintenance requests.
 */
@Service
public class MaintenanceRequestService {

    // Allowed status transitions. Anything not listed here is rejected.
    // RESOLVED is terminal.
    private static final Map<MaintenanceStatus, Set<MaintenanceStatus>> ALLOWED_TRANSITIONS = Map.of(
            MaintenanceStatus.PENDING,     Set.of(MaintenanceStatus.ASSIGNED),
            MaintenanceStatus.ASSIGNED,    Set.of(MaintenanceStatus.IN_PROGRESS, MaintenanceStatus.RESOLVED),
            MaintenanceStatus.IN_PROGRESS, Set.of(MaintenanceStatus.RESOLVED, MaintenanceStatus.ASSIGNED),
            MaintenanceStatus.RESOLVED,    Set.of()
    );

    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public MaintenanceRequestService(
            MaintenanceRequestRepository maintenanceRequestRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ) {
        this.maintenanceRequestRepository = maintenanceRequestRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<MaintenanceRequestResponse> getAllRequests(CustomUserDetails currentUser, int page, int size) {
        ensureAdmin(currentUser);

        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending());

        return maintenanceRequestRepository.findByDeletedFalse(pageable)
                .map(MaintenanceRequestMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<MaintenanceRequestResponse> getMyRequests(CustomUserDetails currentUser, int page, int size) {
        ensureResident(currentUser);

        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending());

        return maintenanceRequestRepository
                .findBySubmittedByIdAndDeletedFalse(currentUser.getId(), pageable)
                .map(MaintenanceRequestMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<MaintenanceRequestResponse> getAssignedRequests(CustomUserDetails currentUser, int page, int size) {
        ensureMaintenanceStaff(currentUser);

        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending());

        return maintenanceRequestRepository
                .findByAssignedToIdAndDeletedFalse(currentUser.getId(), pageable)
                .map(MaintenanceRequestMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public MaintenanceRequestResponse getRequestById(
            Long requestId,
            CustomUserDetails currentUser
    ) {
        MaintenanceRequest request = getRequestEntityById(requestId);
        ensureCanViewRequest(request, currentUser);

        return MaintenanceRequestMapper.toResponse(request);
    }

    @Transactional
    public MaintenanceRequestResponse createRequest(
            CreateMaintenanceRequest request,
            CustomUserDetails currentUser
    ) {
        ensureResident(currentUser);

        User resident = currentUser.getUser();

        MaintenanceRequest maintenanceRequest = new MaintenanceRequest(
                resident,
                trimValue(request.getTitle()),
                trimValue(request.getDescription()),
                trimValue(request.getLocation()),
                request.getPriority()
        );

        MaintenanceRequest savedRequest = maintenanceRequestRepository.save(maintenanceRequest);

        notificationService.createNotificationForActiveUsersByRole(
                UserRole.ADMIN,
                "New maintenance request submitted by " + resident.getName() + ": " + savedRequest.getTitle(),
                NotificationType.MAINTENANCE,
                savedRequest.getId(),
                NotificationReferenceType.MAINTENANCE_REQUEST
        );

        return MaintenanceRequestMapper.toResponse(savedRequest);
    }

    @Transactional
    public MaintenanceRequestResponse assignRequest(
            Long requestId,
            AssignMaintenanceRequest request,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);

        MaintenanceRequest maintenanceRequest = getRequestEntityById(requestId);

        if (maintenanceRequest.getStatus() == MaintenanceStatus.RESOLVED) {
            throw new BadRequestException("Resolved requests cannot be reassigned.");
        }

        User maintenanceStaff = userRepository.findById(request.getAssignedToUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance staff user not found."));

        if (maintenanceStaff.getRole() != UserRole.MAINTENANCE) {
            throw new BadRequestException("Selected user is not a maintenance staff member.");
        }

        if (maintenanceStaff.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Selected maintenance staff account is inactive.");
        }

        User previousAssignee = maintenanceRequest.getAssignedTo();
        boolean isReassignment = previousAssignee != null
                && !previousAssignee.getId().equals(maintenanceStaff.getId());

        maintenanceRequest.setAssignedTo(maintenanceStaff);

        if (maintenanceRequest.getStatus() == MaintenanceStatus.PENDING) {
            maintenanceRequest.setStatus(MaintenanceStatus.ASSIGNED);
        }

        MaintenanceRequest updatedRequest = maintenanceRequestRepository.save(maintenanceRequest);

        notificationService.createNotificationForUser(
                maintenanceStaff.getId(),
                "A maintenance request has been assigned to you: " + updatedRequest.getTitle(),
                NotificationType.MAINTENANCE,
                updatedRequest.getId(),
                NotificationReferenceType.MAINTENANCE_REQUEST
        );

        if (isReassignment) {
            notificationService.createNotificationForUser(
                    previousAssignee.getId(),
                    "A maintenance request previously assigned to you has been reassigned: "
                            + updatedRequest.getTitle(),
                    NotificationType.MAINTENANCE,
                    updatedRequest.getId(),
                    NotificationReferenceType.MAINTENANCE_REQUEST
            );
        }

        if (updatedRequest.getSubmittedBy() != null) {
            notificationService.createNotificationForUser(
                    updatedRequest.getSubmittedBy().getId(),
                    "Your maintenance request has been assigned to maintenance staff: " + updatedRequest.getTitle(),
                    NotificationType.MAINTENANCE,
                    updatedRequest.getId(),
                    NotificationReferenceType.MAINTENANCE_REQUEST
            );
        }

        return MaintenanceRequestMapper.toResponse(updatedRequest);
    }

    @Transactional
    public MaintenanceRequestResponse updateStatus(
            Long requestId,
            UpdateMaintenanceStatusRequest request,
            CustomUserDetails currentUser
    ) {
        MaintenanceRequest maintenanceRequest = getRequestEntityById(requestId);
        ensureCanUpdateStatus(maintenanceRequest, currentUser);

        if (maintenanceRequest.getAssignedTo() == null) {
            throw new BadRequestException("Request must be assigned before status can be updated.");
        }

        MaintenanceStatus current = maintenanceRequest.getStatus();
        MaintenanceStatus requested = request.getStatus();
        Set<MaintenanceStatus> allowed = ALLOWED_TRANSITIONS.getOrDefault(current, Set.of());

        if (!allowed.contains(requested)) {
            throw new BadRequestException(
                    "Invalid status transition from " + current + " to " + requested + ".");
        }

        maintenanceRequest.setStatus(requested);

        MaintenanceRequest updatedRequest = maintenanceRequestRepository.save(maintenanceRequest);

        if (updatedRequest.getSubmittedBy() != null) {
            notificationService.createNotificationForUser(
                    updatedRequest.getSubmittedBy().getId(),
                    "Your maintenance request status has been updated to "
                            + updatedRequest.getStatus().name()
                            + ": "
                            + updatedRequest.getTitle(),
                    NotificationType.MAINTENANCE,
                    updatedRequest.getId(),
                    NotificationReferenceType.MAINTENANCE_REQUEST
            );
        }

        return MaintenanceRequestMapper.toResponse(updatedRequest);
    }

    private MaintenanceRequest getRequestEntityById(Long requestId) {
        return maintenanceRequestRepository.findByIdAndDeletedFalse(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance request not found."));
    }

    private void ensureCanViewRequest(
            MaintenanceRequest request,
            CustomUserDetails currentUser
    ) {
        if (currentUser == null) {
            throw new ForbiddenException("Authentication is required.");
        }

        UserRole role = currentUser.getUser().getRole();

        if (role == UserRole.ADMIN) {
            return;
        }

        if (role == UserRole.RESIDENT &&
                request.getSubmittedBy() != null &&
                request.getSubmittedBy().getId().equals(currentUser.getId())) {
            return;
        }

        if (role == UserRole.MAINTENANCE &&
                request.getAssignedTo() != null &&
                request.getAssignedTo().getId().equals(currentUser.getId())) {
            return;
        }

        throw new ForbiddenException("You do not have permission to view this maintenance request.");
    }

    private void ensureCanUpdateStatus(
            MaintenanceRequest request,
            CustomUserDetails currentUser
    ) {
        if (currentUser == null) {
            throw new ForbiddenException("Authentication is required.");
        }

        UserRole role = currentUser.getUser().getRole();

        if (role == UserRole.ADMIN) {
            return;
        }

        if (role == UserRole.MAINTENANCE &&
                request.getAssignedTo() != null &&
                request.getAssignedTo().getId().equals(currentUser.getId())) {
            return;
        }

        throw new ForbiddenException("You do not have permission to update this maintenance request.");
    }

    private void ensureAdmin(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Only admin users can perform this action.");
        }
    }

    private void ensureResident(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.RESIDENT) {
            throw new ForbiddenException("Only resident users can perform this action.");
        }
    }

    private void ensureMaintenanceStaff(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.MAINTENANCE) {
            throw new ForbiddenException("Only maintenance staff can perform this action.");
        }
    }

    private String trimValue(String value) {
        if (value == null) {
            return null;
        }

        return value.trim();
    }
}