package com.systemdesign.melawis.visitor.dto;

import jakarta.validation.constraints.Size;

public class ReviewVisitorPassRequest {

    @Size(max = 500, message = "Admin note must not exceed 500 characters.")
    private String adminNote;

    public ReviewVisitorPassRequest() {
    }

    public ReviewVisitorPassRequest(String adminNote) {
        this.adminNote = adminNote;
    }

    public String getAdminNote() {
        return adminNote;
    }

    public void setAdminNote(String adminNote) {
        this.adminNote = adminNote;
    }
}
