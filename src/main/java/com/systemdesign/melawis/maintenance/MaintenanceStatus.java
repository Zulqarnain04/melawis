package com.systemdesign.melawis.maintenance;

/**
 * Status of a maintenance request.
 *
 * PENDING = submitted by resident, not assigned yet
 * ASSIGNED = assigned to maintenance staff
 * IN_PROGRESS = staff is working on it
 * RESOLVED = issue has been completed
 */
public enum MaintenanceStatus {
    PENDING,
    ASSIGNED,
    IN_PROGRESS,
    RESOLVED
}