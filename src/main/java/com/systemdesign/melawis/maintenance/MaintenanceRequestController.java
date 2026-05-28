package com.systemdesign.melawis.maintenance;

import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.maintenance.dto.AssignMaintenanceRequest;
import com.systemdesign.melawis.maintenance.dto.CreateMaintenanceRequest;
import com.systemdesign.melawis.maintenance.dto.MaintenanceRequestResponse;
import com.systemdesign.melawis.maintenance.dto.UpdateMaintenanceStatusRequest;
import com.systemdesign.melawis.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Maintenance Request APIs.
 */
@RestController
@RequestMapping("/api/maintenance-requests")
public class MaintenanceRequestController {

    private final MaintenanceRequestService maintenanceRequestService;

    public MaintenanceRequestController(MaintenanceRequestService maintenanceRequestService) {
        this.maintenanceRequestService = maintenanceRequestService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<MaintenanceRequestResponse>>> getAllRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        Page<MaintenanceRequestResponse> response = maintenanceRequestService.getAllRequests(currentUser, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("Maintenance requests retrieved successfully.", response)
        );
    }

    @GetMapping("/my-requests")
    public ResponseEntity<ApiResponse<Page<MaintenanceRequestResponse>>> getMyRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        Page<MaintenanceRequestResponse> response = maintenanceRequestService.getMyRequests(currentUser, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("My maintenance requests retrieved successfully.", response)
        );
    }

    @GetMapping("/assigned")
    public ResponseEntity<ApiResponse<Page<MaintenanceRequestResponse>>> getAssignedRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        Page<MaintenanceRequestResponse> response = maintenanceRequestService.getAssignedRequests(currentUser, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("Assigned maintenance requests retrieved successfully.", response)
        );
    }

    @GetMapping("/{requestId}")
    public ResponseEntity<ApiResponse<MaintenanceRequestResponse>> getRequestById(
            @PathVariable Long requestId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        MaintenanceRequestResponse response = maintenanceRequestService.getRequestById(requestId, currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("Maintenance request retrieved successfully.", response)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MaintenanceRequestResponse>> createRequest(
            @Valid @RequestBody CreateMaintenanceRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        MaintenanceRequestResponse response = maintenanceRequestService.createRequest(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Maintenance request submitted successfully.", response)
        );
    }

    @PutMapping("/{requestId}/assign")
    public ResponseEntity<ApiResponse<MaintenanceRequestResponse>> assignRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody AssignMaintenanceRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        MaintenanceRequestResponse response = maintenanceRequestService.assignRequest(
                requestId,
                request,
                currentUser
        );

        return ResponseEntity.ok(
                ApiResponse.success("Maintenance request assigned successfully.", response)
        );
    }

    @PutMapping("/{requestId}/status")
    public ResponseEntity<ApiResponse<MaintenanceRequestResponse>> updateStatus(
            @PathVariable Long requestId,
            @Valid @RequestBody UpdateMaintenanceStatusRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        MaintenanceRequestResponse response = maintenanceRequestService.updateStatus(
                requestId,
                request,
                currentUser
        );

        return ResponseEntity.ok(
                ApiResponse.success("Maintenance request status updated successfully.", response)
        );
    }

    private CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new ForbiddenException("Authentication is required.");
        }

        return currentUser;
    }
}