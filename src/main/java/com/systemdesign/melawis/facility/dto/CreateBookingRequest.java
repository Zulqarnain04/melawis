package com.systemdesign.melawis.facility.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateBookingRequest {

    @NotNull(message = "Facility ID is required.")
    private Long facilityId;

    @NotNull(message = "Booking date is required.")
    private LocalDate bookingDate;

    @NotNull(message = "Start time is required.")
    private LocalTime startTime;

    @NotNull(message = "End time is required.")
    private LocalTime endTime;

    @NotNull(message = "Number of guests is required.")
    @Min(value = 1, message = "Guests must be at least 1.")
    @Max(value = 500, message = "Guests must not exceed 500.")
    private Integer guests;

    @NotBlank(message = "Purpose is required.")
    @Size(max = 300, message = "Purpose must not exceed 300 characters.")
    private String purpose;

    public CreateBookingRequest() {
    }

    public CreateBookingRequest(
            Long facilityId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            Integer guests,
            String purpose
    ) {
        this.facilityId = facilityId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.guests = guests;
        this.purpose = purpose;
    }

    public Long getFacilityId() {
        return facilityId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Integer getGuests() {
        return guests;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setFacilityId(Long facilityId) {
        this.facilityId = facilityId;
    }

    public void setBookingDate(LocalDate bookingDate) {
        this.bookingDate = bookingDate;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public void setGuests(Integer guests) {
        this.guests = guests;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
}
