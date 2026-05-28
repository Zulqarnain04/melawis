package com.systemdesign.melawis.dashboard.dto;

import com.systemdesign.melawis.announcement.dto.AnnouncementResponse;
import com.systemdesign.melawis.maintenance.dto.MaintenanceRequestResponse;

import java.util.List;

/**
 * Response DTO for Admin dashboard summary.
 */
public class AdminDashboardResponse {

    private long totalActiveUsers;
    private long totalResidents;
    private long totalMaintenanceStaff;
    private long totalAnnouncements;
    private long totalHouseRules;

    private long totalMaintenanceRequests;
    private long pendingMaintenanceRequests;
    private long assignedMaintenanceRequests;
    private long inProgressMaintenanceRequests;
    private long resolvedMaintenanceRequests;

    private long unreadNotifications;

    private List<AnnouncementResponse> recentAnnouncements;
    private List<MaintenanceRequestResponse> recentMaintenanceRequests;

    public AdminDashboardResponse() {
    }

    public AdminDashboardResponse(
            long totalActiveUsers,
            long totalResidents,
            long totalMaintenanceStaff,
            long totalAnnouncements,
            long totalHouseRules,
            long totalMaintenanceRequests,
            long pendingMaintenanceRequests,
            long assignedMaintenanceRequests,
            long inProgressMaintenanceRequests,
            long resolvedMaintenanceRequests,
            long unreadNotifications,
            List<AnnouncementResponse> recentAnnouncements,
            List<MaintenanceRequestResponse> recentMaintenanceRequests
    ) {
        this.totalActiveUsers = totalActiveUsers;
        this.totalResidents = totalResidents;
        this.totalMaintenanceStaff = totalMaintenanceStaff;
        this.totalAnnouncements = totalAnnouncements;
        this.totalHouseRules = totalHouseRules;
        this.totalMaintenanceRequests = totalMaintenanceRequests;
        this.pendingMaintenanceRequests = pendingMaintenanceRequests;
        this.assignedMaintenanceRequests = assignedMaintenanceRequests;
        this.inProgressMaintenanceRequests = inProgressMaintenanceRequests;
        this.resolvedMaintenanceRequests = resolvedMaintenanceRequests;
        this.unreadNotifications = unreadNotifications;
        this.recentAnnouncements = recentAnnouncements;
        this.recentMaintenanceRequests = recentMaintenanceRequests;
    }

    public long getTotalActiveUsers() {
        return totalActiveUsers;
    }

    public long getTotalResidents() {
        return totalResidents;
    }

    public long getTotalMaintenanceStaff() {
        return totalMaintenanceStaff;
    }

    public long getTotalAnnouncements() {
        return totalAnnouncements;
    }

    public long getTotalHouseRules() {
        return totalHouseRules;
    }

    public long getTotalMaintenanceRequests() {
        return totalMaintenanceRequests;
    }

    public long getPendingMaintenanceRequests() {
        return pendingMaintenanceRequests;
    }

    public long getAssignedMaintenanceRequests() {
        return assignedMaintenanceRequests;
    }

    public long getInProgressMaintenanceRequests() {
        return inProgressMaintenanceRequests;
    }

    public long getResolvedMaintenanceRequests() {
        return resolvedMaintenanceRequests;
    }

    public long getUnreadNotifications() {
        return unreadNotifications;
    }

    public List<AnnouncementResponse> getRecentAnnouncements() {
        return recentAnnouncements;
    }

    public List<MaintenanceRequestResponse> getRecentMaintenanceRequests() {
        return recentMaintenanceRequests;
    }

    public void setTotalActiveUsers(long totalActiveUsers) {
        this.totalActiveUsers = totalActiveUsers;
    }

    public void setTotalResidents(long totalResidents) {
        this.totalResidents = totalResidents;
    }

    public void setTotalMaintenanceStaff(long totalMaintenanceStaff) {
        this.totalMaintenanceStaff = totalMaintenanceStaff;
    }

    public void setTotalAnnouncements(long totalAnnouncements) {
        this.totalAnnouncements = totalAnnouncements;
    }

    public void setTotalHouseRules(long totalHouseRules) {
        this.totalHouseRules = totalHouseRules;
    }

    public void setTotalMaintenanceRequests(long totalMaintenanceRequests) {
        this.totalMaintenanceRequests = totalMaintenanceRequests;
    }

    public void setPendingMaintenanceRequests(long pendingMaintenanceRequests) {
        this.pendingMaintenanceRequests = pendingMaintenanceRequests;
    }

    public void setAssignedMaintenanceRequests(long assignedMaintenanceRequests) {
        this.assignedMaintenanceRequests = assignedMaintenanceRequests;
    }

    public void setInProgressMaintenanceRequests(long inProgressMaintenanceRequests) {
        this.inProgressMaintenanceRequests = inProgressMaintenanceRequests;
    }

    public void setResolvedMaintenanceRequests(long resolvedMaintenanceRequests) {
        this.resolvedMaintenanceRequests = resolvedMaintenanceRequests;
    }

    public void setUnreadNotifications(long unreadNotifications) {
        this.unreadNotifications = unreadNotifications;
    }

    public void setRecentAnnouncements(List<AnnouncementResponse> recentAnnouncements) {
        this.recentAnnouncements = recentAnnouncements;
    }

    public void setRecentMaintenanceRequests(List<MaintenanceRequestResponse> recentMaintenanceRequests) {
        this.recentMaintenanceRequests = recentMaintenanceRequests;
    }
}