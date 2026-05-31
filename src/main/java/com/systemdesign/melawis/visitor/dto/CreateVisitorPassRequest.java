package com.systemdesign.melawis.visitor.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public class CreateVisitorPassRequest {

    @NotBlank(message = "Visitor name is required.")
    @Size(max = 150, message = "Visitor name must not exceed 150 characters.")
    private String visitorName;

    @Size(max = 20, message = "Visitor IC must not exceed 20 characters.")
    private String visitorIc;

    @Pattern(
            regexp = "^$|^[A-Za-z0-9 \\-]{1,20}$",
            message = "Invalid vehicle plate format."
    )
    private String visitorVehicle;

    @NotNull(message = "Visit date is required.")
    private LocalDate visitDate;

    @NotNull(message = "Visit time is required.")
    private LocalTime visitTime;

    @NotBlank(message = "Purpose is required.")
    @Size(max = 200, message = "Purpose must not exceed 200 characters.")
    private String purpose;

    public CreateVisitorPassRequest() {
    }

    public CreateVisitorPassRequest(
            String visitorName,
            String visitorIc,
            String visitorVehicle,
            LocalDate visitDate,
            LocalTime visitTime,
            String purpose
    ) {
        this.visitorName = visitorName;
        this.visitorIc = visitorIc;
        this.visitorVehicle = visitorVehicle;
        this.visitDate = visitDate;
        this.visitTime = visitTime;
        this.purpose = purpose;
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
}
