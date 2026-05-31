package com.systemdesign.melawis.notification;

/**
 * Identifies what record the notification refers to.
 *
 * Example:
 * referenceType = ANNOUNCEMENT
 * referenceId = 5
 *
 * This means the notification is related to announcement ID 5.
 */
public enum NotificationReferenceType {
    ANNOUNCEMENT,
    HOUSE_RULE,
    MAINTENANCE_REQUEST,
    FACILITY_BOOKING,
    VISITOR_PASS,
    NONE
}