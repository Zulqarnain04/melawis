package com.systemdesign.melawis.maintenance.dto;

import com.systemdesign.melawis.maintenance.MaintenancePriority;
import com.systemdesign.melawis.maintenance.MaintenanceStatus;

import java.time.LocalDateTime;

/**
 * Safe response DTO for maintenance requests.
 *
 * This avoids returning User entity directly.
 */
public class MaintenanceRequestResponse {

    private Long id;

    private Long submittedById;
    private String submittedByName;
    private String submittedByUnitNo;

    private Long assignedToId;
    private String assignedToName;

    private String title;
    private String description;
    private String location;
    private MaintenancePriority priority;
    private MaintenanceStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MaintenanceRequestResponse() {
    }

    public MaintenanceRequestResponse(
            Long id,
            Long submittedById,
            String submittedByName,
            String submittedByUnitNo,
            Long assignedToId,
            String assignedToName,
            String title,
            String description,
            String location,
            MaintenancePriority priority,
            MaintenanceStatus status,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.submittedById = submittedById;
        this.submittedByName = submittedByName;
        this.submittedByUnitNo = submittedByUnitNo;
        this.assignedToId = assignedToId;
        this.assignedToName = assignedToName;
        this.title = title;
        this.description = description;
        this.location = location;
        this.priority = priority;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getSubmittedById() {
        return submittedById;
    }

    public String getSubmittedByName() {
        return submittedByName;
    }

    public String getSubmittedByUnitNo() {
        return submittedByUnitNo;
    }

    public Long getAssignedToId() {
        return assignedToId;
    }

    public String getAssignedToName() {
        return assignedToName;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLocation() {
        return location;
    }

    public MaintenancePriority getPriority() {
        return priority;
    }

    public MaintenanceStatus getStatus() {
        return status;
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

    public void setSubmittedById(Long submittedById) {
        this.submittedById = submittedById;
    }

    public void setSubmittedByName(String submittedByName) {
        this.submittedByName = submittedByName;
    }

    public void setSubmittedByUnitNo(String submittedByUnitNo) {
        this.submittedByUnitNo = submittedByUnitNo;
    }

    public void setAssignedToId(Long assignedToId) {
        this.assignedToId = assignedToId;
    }

    public void setAssignedToName(String assignedToName) {
        this.assignedToName = assignedToName;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setPriority(MaintenancePriority priority) {
        this.priority = priority;
    }

    public void setStatus(MaintenanceStatus status) {
        this.status = status;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}