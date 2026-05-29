package com.systemdesign.melawis.user.dto;

import com.systemdesign.melawis.user.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by Admin to create a new user.
 */
public class CreateUserRequest {

    @NotBlank(message = "Name is required.")
    @Size(max = 100, message = "Name must not exceed 100 characters.")
    private String name;

    @NotBlank(message = "Email is required.")
    @Email(message = "Email format is invalid.")
    @Size(max = 150, message = "Email must not exceed 150 characters.")
    private String email;

    @NotBlank(message = "Password is required.")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters.")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, and one number."
    )
    private String password;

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

    public CreateUserRequest() {
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }
    public String getUnitNo() { return unitNo; }
    public String getPhoneNo() { return phoneNo; }

    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(UserRole role) { this.role = role; }
    public void setUnitNo(String unitNo) { this.unitNo = unitNo; }
    public void setPhoneNo(String phoneNo) { this.phoneNo = phoneNo; }
}