package com.systemdesign.melawis.facility.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class CreateFacilityRequest {

    @NotBlank(message = "Name is required.")
    @Size(max = 100, message = "Name must not exceed 100 characters.")
    private String name;

    @Size(max = 10, message = "Icon must not exceed 10 characters.")
    private String icon;

    @Size(max = 1000, message = "Description must not exceed 1000 characters.")
    private String description;

    @NotNull(message = "Max guests is required.")
    @Min(value = 1, message = "Max guests must be at least 1.")
    @Max(value = 500, message = "Max guests must not exceed 500.")
    private Integer maxGuests;

    @NotBlank(message = "Operating hours is required.")
    @Size(max = 100, message = "Operating hours must not exceed 100 characters.")
    private String operatingHours;

    @NotNull(message = "Fee per hour is required.")
    @DecimalMin(value = "0.00", message = "Fee per hour must be 0.00 or greater.")
    private BigDecimal feePerHour;

    public CreateFacilityRequest() {
    }

    public CreateFacilityRequest(
            String name,
            String icon,
            String description,
            Integer maxGuests,
            String operatingHours,
            BigDecimal feePerHour
    ) {
        this.name = name;
        this.icon = icon;
        this.description = description;
        this.maxGuests = maxGuests;
        this.operatingHours = operatingHours;
        this.feePerHour = feePerHour;
    }

    public String getName() {
        return name;
    }

    public String getIcon() {
        return icon;
    }

    public String getDescription() {
        return description;
    }

    public Integer getMaxGuests() {
        return maxGuests;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public BigDecimal getFeePerHour() {
        return feePerHour;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMaxGuests(Integer maxGuests) {
        this.maxGuests = maxGuests;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public void setFeePerHour(BigDecimal feePerHour) {
        this.feePerHour = feePerHour;
    }
}
