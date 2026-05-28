package com.systemdesign.melawis.dashboard;

import com.systemdesign.melawis.announcement.AnnouncementRepository;
import com.systemdesign.melawis.announcement.mapper.AnnouncementMapper;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.dashboard.dto.AdminDashboardResponse;
import com.systemdesign.melawis.dashboard.dto.MaintenanceDashboardResponse;
import com.systemdesign.melawis.dashboard.dto.ResidentDashboardResponse;
import com.systemdesign.melawis.houserule.HouseRuleRepository;
import com.systemdesign.melawis.houserule.mapper.HouseRuleMapper;
import com.systemdesign.melawis.maintenance.MaintenanceRequestRepository;
import com.systemdesign.melawis.maintenance.MaintenanceStatus;
import com.systemdesign.melawis.maintenance.mapper.MaintenanceRequestMapper;
import com.systemdesign.melawis.notification.NotificationRepository;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.UserRepository;
import com.systemdesign.melawis.user.UserRole;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for dashboard summaries.
 *
 * Security:
 * - Admin dashboard is only for ADMIN.
 * - Resident dashboard is only for RESIDENT.
 * - Maintenance dashboard is only for MAINTENANCE.
 */
@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final AnnouncementRepository announcementRepository;
    private final HouseRuleRepository houseRuleRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final NotificationRepository notificationRepository;

    public DashboardService(
            UserRepository userRepository,
            AnnouncementRepository announcementRepository,
            HouseRuleRepository houseRuleRepository,
            MaintenanceRequestRepository maintenanceRequestRepository,
            NotificationRepository notificationRepository
    ) {
        this.userRepository = userRepository;
        this.announcementRepository = announcementRepository;
        this.houseRuleRepository = houseRuleRepository;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminDashboard(CustomUserDetails currentUser) {
        ensureRole(currentUser, UserRole.ADMIN);

        return new AdminDashboardResponse(
                userRepository.countByAccountStatus(AccountStatus.ACTIVE),
                userRepository.countByRoleAndAccountStatus(UserRole.RESIDENT, AccountStatus.ACTIVE),
                userRepository.countByRoleAndAccountStatus(UserRole.MAINTENANCE, AccountStatus.ACTIVE),
                announcementRepository.countByDeletedFalse(),
                houseRuleRepository.countByDeletedFalse(),

                maintenanceRequestRepository.countByDeletedFalse(),
                maintenanceRequestRepository.countByStatusAndDeletedFalse(MaintenanceStatus.PENDING),
                maintenanceRequestRepository.countByStatusAndDeletedFalse(MaintenanceStatus.ASSIGNED),
                maintenanceRequestRepository.countByStatusAndDeletedFalse(MaintenanceStatus.IN_PROGRESS),
                maintenanceRequestRepository.countByStatusAndDeletedFalse(MaintenanceStatus.RESOLVED),

                notificationRepository.countByRecipientIdAndReadFalse(currentUser.getId()),

                announcementRepository.findTop5ByDeletedFalseOrderByCreatedAtDesc()
                        .stream()
                        .map(AnnouncementMapper::toResponse)
                        .toList(),

                maintenanceRequestRepository.findTop5ByDeletedFalseOrderByCreatedAtDesc()
                        .stream()
                        .map(MaintenanceRequestMapper::toResponse)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public ResidentDashboardResponse getResidentDashboard(CustomUserDetails currentUser) {
        ensureRole(currentUser, UserRole.RESIDENT);

        Long residentId = currentUser.getId();

        return new ResidentDashboardResponse(
                maintenanceRequestRepository.countBySubmittedByIdAndStatusAndDeletedFalse(
                        residentId,
                        MaintenanceStatus.PENDING
                ),
                maintenanceRequestRepository.countBySubmittedByIdAndStatusAndDeletedFalse(
                        residentId,
                        MaintenanceStatus.ASSIGNED
                ),
                maintenanceRequestRepository.countBySubmittedByIdAndStatusAndDeletedFalse(
                        residentId,
                        MaintenanceStatus.IN_PROGRESS
                ),
                maintenanceRequestRepository.countBySubmittedByIdAndStatusAndDeletedFalse(
                        residentId,
                        MaintenanceStatus.RESOLVED
                ),
                notificationRepository.countByRecipientIdAndReadFalse(residentId),

                announcementRepository.findTop5ByDeletedFalseOrderByCreatedAtDesc()
                        .stream()
                        .map(AnnouncementMapper::toResponse)
                        .toList(),

                houseRuleRepository.findTop5ByDeletedFalseOrderByCreatedAtDesc()
                        .stream()
                        .map(HouseRuleMapper::toResponse)
                        .toList(),

                maintenanceRequestRepository.findTop5BySubmittedByIdAndDeletedFalseOrderByCreatedAtDesc(residentId)
                        .stream()
                        .map(MaintenanceRequestMapper::toResponse)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public MaintenanceDashboardResponse getMaintenanceDashboard(CustomUserDetails currentUser) {
        ensureRole(currentUser, UserRole.MAINTENANCE);

        Long maintenanceStaffId = currentUser.getId();

        return new MaintenanceDashboardResponse(
                maintenanceRequestRepository.countByAssignedToIdAndStatusAndDeletedFalse(
                        maintenanceStaffId,
                        MaintenanceStatus.ASSIGNED
                ),
                maintenanceRequestRepository.countByAssignedToIdAndStatusAndDeletedFalse(
                        maintenanceStaffId,
                        MaintenanceStatus.IN_PROGRESS
                ),
                maintenanceRequestRepository.countByAssignedToIdAndStatusAndDeletedFalse(
                        maintenanceStaffId,
                        MaintenanceStatus.RESOLVED
                ),
                notificationRepository.countByRecipientIdAndReadFalse(maintenanceStaffId),

                announcementRepository.findTop5ByDeletedFalseOrderByCreatedAtDesc()
                        .stream()
                        .map(AnnouncementMapper::toResponse)
                        .toList(),

                maintenanceRequestRepository.findTop5ByAssignedToIdAndDeletedFalseOrderByCreatedAtDesc(maintenanceStaffId)
                        .stream()
                        .map(MaintenanceRequestMapper::toResponse)
                        .toList()
        );
    }

    private void ensureRole(CustomUserDetails currentUser, UserRole requiredRole) {
        if (currentUser == null || currentUser.getUser().getRole() != requiredRole) {
            throw new ForbiddenException("You do not have permission to access this dashboard.");
        }
    }
}