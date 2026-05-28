package com.systemdesign.melawis.dashboard.dto;

import com.systemdesign.melawis.announcement.dto.AnnouncementResponse;
import com.systemdesign.melawis.maintenance.dto.MaintenanceRequestResponse;

import java.util.List;

/**
 * Response DTO for Maintenance Staff dashboard summary.
 */
public class MaintenanceDashboardResponse {

    private long assignedRequests;
    private long inProgressRequests;
    private long resolvedRequests;
    private long unreadNotifications;

    private List<AnnouncementResponse> recentAnnouncements;
    private List<MaintenanceRequestResponse> recentAssignedRequests;

    public MaintenanceDashboardResponse() {
    }

    public MaintenanceDashboardResponse(
            long assignedRequests,
            long inProgressRequests,
            long resolvedRequests,
            long unreadNotifications,
            List<AnnouncementResponse> recentAnnouncements,
            List<MaintenanceRequestResponse> recentAssignedRequests
    ) {
        this.assignedRequests = assignedRequests;
        this.inProgressRequests = inProgressRequests;
        this.resolvedRequests = resolvedRequests;
        this.unreadNotifications = unreadNotifications;
        this.recentAnnouncements = recentAnnouncements;
        this.recentAssignedRequests = recentAssignedRequests;
    }

    public long getAssignedRequests() {
        return assignedRequests;
    }

    public long getInProgressRequests() {
        return inProgressRequests;
    }

    public long getResolvedRequests() {
        return resolvedRequests;
    }

    public long getUnreadNotifications() {
        return unreadNotifications;
    }

    public List<AnnouncementResponse> getRecentAnnouncements() {
        return recentAnnouncements;
    }

    public List<MaintenanceRequestResponse> getRecentAssignedRequests() {
        return recentAssignedRequests;
    }

    public void setAssignedRequests(long assignedRequests) {
        this.assignedRequests = assignedRequests;
    }

    public void setInProgressRequests(long inProgressRequests) {
        this.inProgressRequests = inProgressRequests;
    }

    public void setResolvedRequests(long resolvedRequests) {
        this.resolvedRequests = resolvedRequests;
    }

    public void setUnreadNotifications(long unreadNotifications) {
        this.unreadNotifications = unreadNotifications;
    }

    public void setRecentAnnouncements(List<AnnouncementResponse> recentAnnouncements) {
        this.recentAnnouncements = recentAnnouncements;
    }

    public void setRecentAssignedRequests(List<MaintenanceRequestResponse> recentAssignedRequests) {
        this.recentAssignedRequests = recentAssignedRequests;
    }
}