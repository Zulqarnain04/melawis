package com.systemdesign.melawis.user.dto;

import com.systemdesign.melawis.user.AccountStatus;
import com.systemdesign.melawis.user.UserRole;

import java.time.LocalDateTime;

/**
 * Safe user response DTO.
 *
 * Important:
 * This DTO does not include passwordHash.
 */
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private String unitNo;
    private String phoneNo;
    private AccountStatus accountStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UserResponse() {
    }

    public UserResponse(
            Long id,
            String name,
            String email,
            UserRole role,
            String unitNo,
            String phoneNo,
            AccountStatus accountStatus,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.unitNo = unitNo;
        this.phoneNo = phoneNo;
        this.accountStatus = accountStatus;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public String getUnitNo() {
        return unitNo;
    }

    public String getPhoneNo() {
        return phoneNo;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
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

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public void setUnitNo(String unitNo) {
        this.unitNo = unitNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = phoneNo;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}