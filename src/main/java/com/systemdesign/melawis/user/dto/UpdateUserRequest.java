package com.systemdesign.melawis.user.dto;

import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by Admin to update user details.
 * Password changes use a separate endpoint.
 */
public class UpdateUserRequest {

    @NotBlank(message = "Name is required.")
    @Size(max = 100, message = "Name must not exceed 100 characters.")
    private String name;

    @NotBlank(message = "Email is required.")
    @Email(message = "Email format is invalid.")
    @Size(max = 150, message = "Email must not exceed 150 characters.")
    private String email;

    @NotNull(message = "Role is required.")
    private UserRole role;

    @Size(max = 30, message = "Unit number must not exceed 30 characters.")
    private String unitNo;

    // Allows null (field is optional).
    // When provided, must be a recognisable phone number format.
    // Allows empty string so the frontend can send "" to clear the field.
    @Pattern(
            regexp = "^$|^[+\\d][\\d\\s\\-().]{6,28}$",
            message = "Phone number format is invalid. Use digits, spaces, +, -, or parentheses (7–30 characters)."
    )
    @Size(max = 30, message = "Phone number must not exceed 30 characters.")
    private String phoneNo;

    @NotNull(message = "Account status is required.")
    private AccountStatus accountStatus;

    public UpdateUserRequest() {
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public UserRole getRole() { return role; }
    public String getUnitNo() { return unitNo; }
    public String getPhoneNo() { return phoneNo; }
    public AccountStatus getAccountStatus() { return accountStatus; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(UserRole role) { this.role = role; }
    public void setUnitNo(String unitNo) { this.unitNo = unitNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }
    public void setAccountStatus(AccountStatus accountStatus) { this.accountStatus = accountStatus; }
}