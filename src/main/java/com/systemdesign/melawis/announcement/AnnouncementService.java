package com.systemdesign.melawis.announcement;

import com.systemdesign.melawis.announcement.dto.AnnouncementResponse;
import com.systemdesign.melawis.announcement.dto.CreateAnnouncementRequest;
import com.systemdesign.melawis.announcement.dto.UpdateAnnouncementRequest;
import com.systemdesign.melawis.announcement.mapper.AnnouncementMapper;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.exception.ResourceNotFoundException;
import com.systemdesign.melawis.notification.NotificationReferenceType;
import com.systemdesign.melawis.notification.NotificationService;
import com.systemdesign.melawis.notification.NotificationType;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for announcement management.
 */
@Service
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final NotificationService notificationService;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            NotificationService notificationService
    ) {
        this.announcementRepository = announcementRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public Page<AnnouncementResponse> getAllAnnouncements(int page, int size) {
        Sort sort = Sort.by(Sort.Order.desc("pinned"), Sort.Order.desc("createdAt"));
        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), sort);

        return announcementRepository.findByDeletedFalse(pageable)
                .map(AnnouncementMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public AnnouncementResponse getAnnouncementById(Long announcementId) {
        Announcement announcement = getAnnouncementEntityById(announcementId);

        return AnnouncementMapper.toResponse(announcement);
    }

    @Transactional
    public AnnouncementResponse createAnnouncement(
            CreateAnnouncementRequest request,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);

        User admin = currentUser.getUser();

        Announcement announcement = new Announcement(
                trimValue(request.getTitle()),
                trimValue(request.getContent()),
                request.getCategory(),
                admin
        );

        Announcement savedAnnouncement = announcementRepository.save(announcement);

        notificationService.createNotificationForAllActiveUsersExcept(
                admin.getId(),
                "New announcement posted: " + savedAnnouncement.getTitle(),
                NotificationType.ANNOUNCEMENT,
                savedAnnouncement.getId(),
                NotificationReferenceType.ANNOUNCEMENT
        );

        return AnnouncementMapper.toResponse(savedAnnouncement);
    }

    @Transactional
    public AnnouncementResponse updateAnnouncement(
            Long announcementId,
            UpdateAnnouncementRequest request,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);

        Announcement announcement = getAnnouncementEntityById(announcementId);

        announcement.setTitle(trimValue(request.getTitle()));
        announcement.setContent(trimValue(request.getContent()));
        announcement.setCategory(request.getCategory());

        Announcement updatedAnnouncement = announcementRepository.save(announcement);

        notificationService.createNotificationForAllActiveUsersExcept(
                currentUser.getId(),
                "Announcement updated: " + updatedAnnouncement.getTitle(),
                NotificationType.ANNOUNCEMENT,
                updatedAnnouncement.getId(),
                NotificationReferenceType.ANNOUNCEMENT
        );

        return AnnouncementMapper.toResponse(updatedAnnouncement);
    }

    @Transactional
    public void deleteAnnouncement(
            Long announcementId,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);

        Announcement announcement = getAnnouncementEntityById(announcementId);
        announcement.setDeleted(true);

        announcementRepository.save(announcement);
    }

    @Transactional
    public AnnouncementResponse pinAnnouncement(Long announcementId, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);
        Announcement announcement = getAnnouncementEntityById(announcementId);
        announcement.setPinned(true);
        return AnnouncementMapper.toResponse(announcementRepository.save(announcement));
    }

    @Transactional
    public AnnouncementResponse unpinAnnouncement(Long announcementId, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);
        Announcement announcement = getAnnouncementEntityById(announcementId);
        announcement.setPinned(false);
        return AnnouncementMapper.toResponse(announcementRepository.save(announcement));
    }

    private Announcement getAnnouncementEntityById(Long announcementId) {
        return announcementRepository.findByIdAndDeletedFalse(announcementId)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found."));
    }

    private void ensureAdmin(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Only admin users can perform this action.");
        }
    }

    private String trimValue(String value) {
        if (value == null) {
            return null;
        }

        return value.trim();
    }
}