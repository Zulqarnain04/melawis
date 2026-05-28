package com.systemdesign.melawis.dashboard;

import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.dashboard.dto.AdminDashboardResponse;
import com.systemdesign.melawis.dashboard.dto.MaintenanceDashboardResponse;
import com.systemdesign.melawis.dashboard.dto.ResidentDashboardResponse;
import com.systemdesign.melawis.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Dashboard APIs for Admin, Resident, and Maintenance Staff.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/admin")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getAdminDashboard(
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        AdminDashboardResponse response = dashboardService.getAdminDashboard(currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("Admin dashboard retrieved successfully.", response)
        );
    }

    @GetMapping("/resident")
    public ResponseEntity<ApiResponse<ResidentDashboardResponse>> getResidentDashboard(
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        ResidentDashboardResponse response = dashboardService.getResidentDashboard(currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("Resident dashboard retrieved successfully.", response)
        );
    }

    @GetMapping("/maintenance")
    public ResponseEntity<ApiResponse<MaintenanceDashboardResponse>> getMaintenanceDashboard(
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        MaintenanceDashboardResponse response = dashboardService.getMaintenanceDashboard(currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("Maintenance dashboard retrieved successfully.", response)
        );
    }

    private CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new ForbiddenException("Authentication is required.");
        }

        return currentUser;
    }
}