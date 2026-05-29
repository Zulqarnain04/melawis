package com.systemdesign.melawis.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by an authenticated user to change their own password.
 */
public class ChangePasswordRequest {

    @NotBlank(message = "Current password is required.")
    @Size(max = 200, message = "Current password must not exceed 200 characters.")
    private String currentPassword;

    @NotBlank(message = "New password is required.")
    @Size(min = 8, max = 100, message = "New password must be between 8 and 100 characters.")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "New password must contain at least one uppercase letter, one lowercase letter, and one number."
    )
    private String newPassword;

    public ChangePasswordRequest() {
    }

    public String getCurrentPassword() {
        return currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
