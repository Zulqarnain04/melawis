package com.systemdesign.melawis.maintenance.dto;

import com.systemdesign.melawis.maintenance.MaintenanceStatus;
import jakarta.validation.constraints.NotNull;

/**
 * Request DTO used by Admin or assigned Maintenance Staff to update request status.
 */
public class UpdateMaintenanceStatusRequest {

    @NotNull(message = "Status is required.")
    private MaintenanceStatus status;

    public UpdateMaintenanceStatusRequest() {
    }

    public MaintenanceStatus getStatus() {
        return status;
    }

    public void setStatus(MaintenanceStatus status) {
        this.status = status;
    }
}