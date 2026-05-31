package com.systemdesign.melawis.announcement.mapper;

import com.systemdesign.melawis.announcement.Announcement;
import com.systemdesign.melawis.announcement.dto.AnnouncementResponse;

/**
 * Converts Announcement entity to AnnouncementResponse DTO.
 */
public class AnnouncementMapper {

    private AnnouncementMapper() {
        // Utility class. No object creation needed.
    }

    public static AnnouncementResponse toResponse(Announcement announcement) {
        if (announcement == null) {
            return null;
        }

        Long postedById = announcement.getPostedBy() == null
                ? null
                : announcement.getPostedBy().getId();

        String postedByName = announcement.getPostedBy() == null
                ? null
                : announcement.getPostedBy().getName();

        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getContent(),
                announcement.getCategory(),
                postedById,
                postedByName,
                announcement.isPinned(),
                announcement.getCreatedAt(),
                announcement.getUpdatedAt()
        );
    }
}