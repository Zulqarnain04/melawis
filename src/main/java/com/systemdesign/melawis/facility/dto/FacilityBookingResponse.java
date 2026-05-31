package com.systemdesign.melawis.facility.dto;

import com.systemdesign.melawis.facility.BookingStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class FacilityBookingResponse {

    private Long id;
    private Long facilityId;
    private String facilityName;
    private Long residentId;
    private String residentName;
    private String residentUnit;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private int guests;
    private String purpose;
    private BookingStatus status;
    private String adminNote;
    private String reviewedByName;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FacilityBookingResponse() {
    }

    public FacilityBookingResponse(
            Long id,
            Long facilityId,
            String facilityName,
            Long residentId,
            String residentName,
            String residentUnit,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime,
            int guests,
            String purpose,
            BookingStatus status,
            String adminNote,
            String reviewedByName,
            LocalDateTime reviewedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.facilityId = facilityId;
        this.facilityName = facilityName;
        this.residentId = residentId;
        this.residentName = residentName;
        this.residentUnit = residentUnit;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.guests = guests;
        this.purpose = purpose;
        this.status = status;
        this.adminNote = adminNote;
        this.reviewedByName = reviewedByName;
        this.reviewedAt = reviewedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getFacilityId() {
        return facilityId;
    }

    public String getFacilityName() {
        return facilityName;
    }

    public Long getResidentId() {
        return residentId;
    }

    public String getResidentName() {
        return residentName;
    }

    public String getResidentUnit() {
        return residentUnit;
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

    public int getGuests() {
        return guests;
    }

    public String getPurpose() {
        return purpose;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public String getReviewedByName() {
        return reviewedByName;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setFacilityId(Long facilityId) {
        this.facilityId = facilityId;
    }

    public void setFacilityName(String facilityName) {
        this.facilityName = facilityName;
    }

    public void setResidentId(Long residentId) {
        this.residentId = residentId;
    }

    public void setResidentName(String residentName) {
        this.residentName = residentName;
    }

    public void setResidentUnit(String residentUnit) {
        this.residentUnit = residentUnit;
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

    public void setGuests(int guests) {
        this.guests = guests;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }

    public void setReviewedByName(String reviewedByName) {
        this.reviewedByName = reviewedByName;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
