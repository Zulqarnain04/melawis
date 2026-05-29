package com.systemdesign.melawis.maintenance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for maintenance_requests table.
 *
 * EntityGraph eagerly fetches submittedBy/assignedTo so list endpoints don't
 * trigger N+1 lazy loads when the mapper reads the related users.
 */
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

    @EntityGraph(attributePaths = {"submittedBy", "assignedTo"})
    Page<MaintenanceRequest> findByDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"submittedBy", "assignedTo"})
    List<MaintenanceRequest> findTop5ByDeletedFalseOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"submittedBy", "assignedTo"})
    Optional<MaintenanceRequest> findByIdAndDeletedFalse(Long id);

    @EntityGraph(attributePaths = {"submittedBy", "assignedTo"})
    Page<MaintenanceRequest> findBySubmittedByIdAndDeletedFalse(Long submittedById, Pageable pageable);

    @EntityGraph(attributePaths = {"submittedBy", "assignedTo"})
    List<MaintenanceRequest> findTop5BySubmittedByIdAndDeletedFalseOrderByCreatedAtDesc(Long submittedById);

    @EntityGraph(attributePaths = {"submittedBy", "assignedTo"})
    Page<MaintenanceRequest> findByAssignedToIdAndDeletedFalse(Long assignedToId, Pageable pageable);

    @EntityGraph(attributePaths = {"submittedBy", "assignedTo"})
    List<MaintenanceRequest> findTop5ByAssignedToIdAndDeletedFalseOrderByCreatedAtDesc(Long assignedToId);

    long countByDeletedFalse();

    long countByStatusAndDeletedFalse(MaintenanceStatus status);

    long countBySubmittedByIdAndStatusAndDeletedFalse(Long submittedById, MaintenanceStatus status);

    long countByAssignedToIdAndStatusAndDeletedFalse(Long assignedToId, MaintenanceStatus status);
}