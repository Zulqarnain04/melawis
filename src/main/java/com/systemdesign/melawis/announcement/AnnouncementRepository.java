package com.systemdesign.melawis.announcement;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for announcements table.
 */
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    Page<Announcement> findByDeletedFalse(Pageable pageable);

    List<Announcement> findTop5ByDeletedFalseOrderByCreatedAtDesc();

    Optional<Announcement> findByIdAndDeletedFalse(Long id);

    long countByDeletedFalse();
}