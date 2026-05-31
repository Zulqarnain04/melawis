package com.systemdesign.melawis.facility.mapper;

import com.systemdesign.melawis.facility.Facility;
import com.systemdesign.melawis.facility.FacilityBooking;
import com.systemdesign.melawis.facility.dto.FacilityBookingResponse;
import com.systemdesign.melawis.facility.dto.FacilityResponse;
import com.systemdesign.melawis.user.User;

public class FacilityMapper {

    private FacilityMapper() {
    }

    public static FacilityResponse toFacilityResponse(Facility facility) {
        if (facility == null) {
            return null;
        }

        return new FacilityResponse(
                facility.getId(),
                facility.getName(),
                facility.getIcon(),
                facility.getDescription(),
                facility.getMaxGuests(),
                facility.getOperatingHours(),
                facility.getFeePerHour(),
                facility.getCreatedAt(),
                facility.getUpdatedAt()
        );
    }

    public static FacilityBookingResponse toBookingResponse(FacilityBooking booking) {
        if (booking == null) {
            return null;
        }

        Facility facility = booking.getFacility();
        User resident = booking.getResident();
        User reviewedBy = booking.getReviewedBy();

        return new FacilityBookingResponse(
                booking.getId(),
                facility == null ? null : facility.getId(),
                facility == null ? null : facility.getName(),
                resident == null ? null : resident.getId(),
                resident == null ? null : resident.getName(),
                resident == null ? null : resident.getUnitNo(),
                booking.getBookingDate(),
                booking.getStartTime(),
                booking.getEndTime(),
                booking.getGuests(),
                booking.getPurpose(),
                booking.getStatus(),
                booking.getAdminNote(),
                reviewedBy == null ? null : reviewedBy.getName(),
                booking.getReviewedAt(),
                booking.getCreatedAt(),
                booking.getUpdatedAt()
        );
    }
}
