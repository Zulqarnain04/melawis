package com.systemdesign.melawis.dashboard.dto;

import com.systemdesign.melawis.announcement.dto.AnnouncementResponse;
import com.systemdesign.melawis.houserule.dto.HouseRuleResponse;
import com.systemdesign.melawis.maintenance.dto.MaintenanceRequestResponse;

import java.util.List;

/**
 * Response DTO for Resident dashboard summary.
 */
public class ResidentDashboardResponse {

    private long myPendingRequests;
    private long myAssignedRequests;
    private long myInProgressRequests;
    private long myResolvedRequests;
    private long unreadNotifications;

    private List<AnnouncementResponse> recentAnnouncements;
    private List<HouseRuleResponse> recentHouseRules;
    private List<MaintenanceRequestResponse> recentMaintenanceRequests;

    public ResidentDashboardResponse() {
    }

    public ResidentDashboardResponse(
            long myPendingRequests,
            long myAssignedRequests,
            long myInProgressRequests,
            long myResolvedRequests,
            long unreadNotifications,
            List<AnnouncementResponse> recentAnnouncements,
            List<HouseRuleResponse> recentHouseRules,
            List<MaintenanceRequestResponse> recentMaintenanceRequests
    ) {
        this.myPendingRequests = myPendingRequests;
        this.myAssignedRequests = myAssignedRequests;
        this.myInProgressRequests = myInProgressRequests;
        this.myResolvedRequests = myResolvedRequests;
        this.unreadNotifications = unreadNotifications;
        this.recentAnnouncements = recentAnnouncements;
        this.recentHouseRules = recentHouseRules;
        this.recentMaintenanceRequests = recentMaintenanceRequests;
    }

    public long getMyPendingRequests() {
        return myPendingRequests;
    }

    public long getMyAssignedRequests() {
        return myAssignedRequests;
    }

    public long getMyInProgressRequests() {
        return myInProgressRequests;
    }

    public long getMyResolvedRequests() {
        return myResolvedRequests;
    }

    public long getUnreadNotifications() {
        return unreadNotifications;
    }

    public List<AnnouncementResponse> getRecentAnnouncements() {
        return recentAnnouncements;
    }

    public List<HouseRuleResponse> getRecentHouseRules() {
        return recentHouseRules;
    }

    public List<MaintenanceRequestResponse> getRecentMaintenanceRequests() {
        return recentMaintenanceRequests;
    }

    public void setMyPendingRequests(long myPendingRequests) {
        this.myPendingRequests = myPendingRequests;
    }

    public void setMyAssignedRequests(long myAssignedRequests) {
        this.myAssignedRequests = myAssignedRequests;
    }

    public void setMyInProgressRequests(long myInProgressRequests) {
        this.myInProgressRequests = myInProgressRequests;
    }

    public void setMyResolvedRequests(long myResolvedRequests) {
        this.myResolvedRequests = myResolvedRequests;
    }

    public void setUnreadNotifications(long unreadNotifications) {
        this.unreadNotifications = unreadNotifications;
    }

    public void setRecentAnnouncements(List<AnnouncementResponse> recentAnnouncements) {
        this.recentAnnouncements = recentAnnouncements;
    }

    public void setRecentHouseRules(List<HouseRuleResponse> recentHouseRules) {
        this.recentHouseRules = recentHouseRules;
    }

    public void setRecentMaintenanceRequests(List<MaintenanceRequestResponse> recentMaintenanceRequests) {
        this.recentMaintenanceRequests = recentMaintenanceRequests;
    }
}