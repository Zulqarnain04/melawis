package com.systemdesign.melawis.announcement;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for announcements table.
 *
 * EntityGraph eagerly fetches the postedBy User so list endpoints don't
 * trigger N+1 lazy loads when the mapper reads the author's name.
 */
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    @EntityGraph(attributePaths = {"postedBy"})
    Page<Announcement> findByDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"postedBy"})
    List<Announcement> findTop5ByDeletedFalseOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"postedBy"})
    Optional<Announcement> findByIdAndDeletedFalse(Long id);

    long countByDeletedFalse();
}