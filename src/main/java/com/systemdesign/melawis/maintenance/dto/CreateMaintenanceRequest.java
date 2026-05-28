package com.systemdesign.melawis.maintenance.dto;

import com.systemdesign.melawis.maintenance.MaintenancePriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO used by Resident to submit a maintenance request.
 */
public class CreateMaintenanceRequest {

    @NotBlank(message = "Title is required.")
    @Size(max = 200, message = "Title must not exceed 200 characters.")
    private String title;

    @NotBlank(message = "Description is required.")
    @Size(max = 2000, message = "Description must not exceed 2000 characters.")
    private String description;

    @NotBlank(message = "Location is required.")
    @Size(max = 150, message = "Location must not exceed 150 characters.")
    private String location;

    @NotNull(message = "Priority is required.")
    private MaintenancePriority priority;

    public CreateMaintenanceRequest() {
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
}