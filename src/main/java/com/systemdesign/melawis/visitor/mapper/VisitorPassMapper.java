package com.systemdesign.melawis.visitor.mapper;

import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.visitor.VisitorPass;
import com.systemdesign.melawis.visitor.dto.VisitorPassResponse;

public class VisitorPassMapper {

    private VisitorPassMapper() {
    }

    public static VisitorPassResponse toResponse(VisitorPass pass) {
        if (pass == null) {
            return null;
        }

        User resident = pass.getResident();
        User reviewedBy = pass.getReviewedBy();

        return new VisitorPassResponse(
                pass.getId(),
                resident == null ? null : resident.getId(),
                resident == null ? null : resident.getName(),
                resident == null ? null : resident.getUnitNo(),
                pass.getVisitorName(),
                pass.getVisitorIc(),
                pass.getVisitorVehicle(),
                pass.getVisitDate(),
                pass.getVisitTime(),
                pass.getPurpose(),
                pass.getStatus(),
                pass.getAdminNote(),
                reviewedBy == null ? null : reviewedBy.getName(),
                pass.getReviewedAt(),
                pass.getCreatedAt(),
                pass.getUpdatedAt()
        );
    }
}
