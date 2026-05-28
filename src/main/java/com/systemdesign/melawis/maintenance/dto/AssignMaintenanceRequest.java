package com.systemdesign.melawis.maintenance.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Request DTO used by Admin to assign a maintenance request to maintenance staff.
 */
public class AssignMaintenanceRequest {

    @NotNull(message = "Maintenance staff user ID is required.")
    private Long assignedToUserId;

    public AssignMaintenanceRequest() {
    }

    public Long getAssignedToUserId() {
        return assignedToUserId;
    }

    public void setAssignedToUserId(Long assignedToUserId) {
        this.assignedToUserId = assignedToUserId;
    }
}