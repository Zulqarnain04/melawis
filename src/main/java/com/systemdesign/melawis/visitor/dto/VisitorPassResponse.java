package com.systemdesign.melawis.visitor.dto;

import com.systemdesign.melawis.visitor.VisitorStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class VisitorPassResponse {

    private Long id;
    private Long residentId;
    private String residentName;
    private String residentUnit;
    private String visitorName;
    private String visitorIc;
    private String visitorVehicle;
    private LocalDate visitDate;
    private LocalTime visitTime;
    private String purpose;
    private VisitorStatus status;
    private String adminNote;
    private String reviewedByName;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public VisitorPassResponse() {
    }

    public VisitorPassResponse(
            Long id,
            Long residentId,
            String residentName,
            String residentUnit,
            String visitorName,
            String visitorIc,
            String visitorVehicle,
            LocalDate visitDate,
            LocalTime visitTime,
            String purpose,
            VisitorStatus status,
            String adminNote,
            String reviewedByName,
            LocalDateTime reviewedAt,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.residentId = residentId;
        this.residentName = residentName;
        this.residentUnit = residentUnit;
        this.visitorName = visitorName;
        this.visitorIc = visitorIc;
        this.visitorVehicle = visitorVehicle;
        this.visitDate = visitDate;
        this.visitTime = visitTime;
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

    public Long getResidentId() {
        return residentId;
    }

    public String getResidentName() {
        return residentName;
    }

    public String getResidentUnit() {
        return residentUnit;
    }

    public String getVisitorName() {
        return visitorName;
    }

    public String getVisitorIc() {
        return visitorIc;
    }

    public String getVisitorVehicle() {
        return visitorVehicle;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public LocalTime getVisitTime() {
        return visitTime;
    }

    public String getPurpose() {
        return purpose;
    }

    public VisitorStatus getStatus() {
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

    public void setResidentId(Long residentId) {
        this.residentId = residentId;
    }

    public void setResidentName(String residentName) {
        this.residentName = residentName;
    }

    public void setResidentUnit(String residentUnit) {
        this.residentUnit = residentUnit;
    }

    public void setVisitorName(String visitorName) {
        this.visitorName = visitorName;
    }

    public void setVisitorIc(String visitorIc) {
        this.visitorIc = visitorIc;
    }

    public void setVisitorVehicle(String visitorVehicle) {
        this.visitorVehicle = visitorVehicle;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    public void setVisitTime(LocalTime visitTime) {
        this.visitTime = visitTime;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public void setStatus(VisitorStatus status) {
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
