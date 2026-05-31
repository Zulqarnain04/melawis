package com.systemdesign.melawis.facility.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FacilityResponse {

    private Long id;
    private String name;
    private String icon;
    private String description;
    private int maxGuests;
    private String operatingHours;
    private BigDecimal feePerHour;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FacilityResponse() {
    }

    public FacilityResponse(
            Long id,
            String name,
            String icon,
            String description,
            int maxGuests,
            String operatingHours,
            BigDecimal feePerHour,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.description = description;
        this.maxGuests = maxGuests;
        this.operatingHours = operatingHours;
        this.feePerHour = feePerHour;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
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

    public int getMaxGuests() {
        return maxGuests;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public BigDecimal getFeePerHour() {
        return feePerHour;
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

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMaxGuests(int maxGuests) {
        this.maxGuests = maxGuests;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public void setFeePerHour(BigDecimal feePerHour) {
        this.feePerHour = feePerHour;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
