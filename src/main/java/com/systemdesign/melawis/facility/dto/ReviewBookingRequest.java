package com.systemdesign.melawis.facility.dto;

import jakarta.validation.constraints.Size;

public class ReviewBookingRequest {

    @Size(max = 500, message = "Admin note must not exceed 500 characters.")
    private String adminNote;

    public ReviewBookingRequest() {
    }

    public ReviewBookingRequest(String adminNote) {
        this.adminNote = adminNote;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }
}
