package com.systemdesign.melawis.maintenance.mapper;

import com.systemdesign.melawis.maintenance.MaintenanceRequest;
import com.systemdesign.melawis.maintenance.dto.MaintenanceRequestResponse;
import com.systemdesign.melawis.user.User;

/**
 * Converts MaintenanceRequest entity to MaintenanceRequestResponse DTO.
 */
public class MaintenanceRequestMapper {

    private MaintenanceRequestMapper() {
        // Utility class. No object creation needed.
    }

    public static MaintenanceRequestResponse toResponse(MaintenanceRequest request) {
        if (request == null) {
            return null;
        }

        User submittedBy = request.getSubmittedBy();
        User assignedTo = request.getAssignedTo();

        return new MaintenanceRequestResponse(
                request.getId(),

                submittedBy == null ? null : submittedBy.getId(),
                submittedBy == null ? null : submittedBy.getName(),
                submittedBy == null ? null : submittedBy.getUnitNo(),

                assignedTo == null ? null : assignedTo.getId(),
                assignedTo == null ? null : assignedTo.getName(),

                request.getTitle(),
                request.getDescription(),
                request.getLocation(),
                request.getPriority(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getUpdatedAt()
        );
    }
}