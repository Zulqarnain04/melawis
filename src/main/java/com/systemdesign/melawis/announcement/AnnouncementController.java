package com.systemdesign.melawis.announcement;

import com.systemdesign.melawis.announcement.dto.AnnouncementResponse;
import com.systemdesign.melawis.announcement.dto.CreateAnnouncementRequest;
import com.systemdesign.melawis.announcement.dto.UpdateAnnouncementRequest;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.security.CustomUserDetails;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Announcement APIs.
 *
 * All logged-in users can view announcements.
 * Only ADMIN can create, update, and delete announcements.
 */
@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<AnnouncementResponse>>> getAllAnnouncements(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication
    ) {
        getCurrentUser(authentication);
        Page<AnnouncementResponse> response = announcementService.getAllAnnouncements(page, size);

        return ResponseEntity.ok(
                ApiResponse.success("Announcements retrieved successfully.", response)
        );
    }

    @GetMapping("/{announcementId}")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> getAnnouncementById(
            @PathVariable Long announcementId,
            Authentication authentication
    ) {
        getCurrentUser(authentication);
        AnnouncementResponse response = announcementService.getAnnouncementById(announcementId);

        return ResponseEntity.ok(
                ApiResponse.success("Announcement retrieved successfully.", response)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AnnouncementResponse>> createAnnouncement(
            @Valid @RequestBody CreateAnnouncementRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        AnnouncementResponse response = announcementService.createAnnouncement(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Announcement created successfully.", response)
        );
    }

    @PutMapping("/{announcementId}")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> updateAnnouncement(
            @PathVariable Long announcementId,
            @Valid @RequestBody UpdateAnnouncementRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        AnnouncementResponse response = announcementService.updateAnnouncement(
                announcementId,
                request,
                currentUser
        );

        return ResponseEntity.ok(
                ApiResponse.success("Announcement updated successfully.", response)
        );
    }

    @PatchMapping("/{announcementId}/pin")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> pinAnnouncement(
            @PathVariable Long announcementId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        AnnouncementResponse response = announcementService.pinAnnouncement(announcementId, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Announcement pinned successfully.", response));
    }

    @PatchMapping("/{announcementId}/unpin")
    public ResponseEntity<ApiResponse<AnnouncementResponse>> unpinAnnouncement(
            @PathVariable Long announcementId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        AnnouncementResponse response = announcementService.unpinAnnouncement(announcementId, currentUser);

        return ResponseEntity.ok(ApiResponse.success("Announcement unpinned successfully.", response));
    }

    @DeleteMapping("/{announcementId}")
    public ResponseEntity<ApiResponse<Void>> deleteAnnouncement(
            @PathVariable Long announcementId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        announcementService.deleteAnnouncement(announcementId, currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("Announcement deleted successfully.")
        );
    }

    private CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new ForbiddenException("Authentication is required.");
        }

        return currentUser;
    }
}