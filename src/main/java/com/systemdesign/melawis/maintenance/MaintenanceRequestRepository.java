package com.systemdesign.melawis.maintenance;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for maintenance_requests table.
 */
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

    Page<MaintenanceRequest> findByDeletedFalse(Pageable pageable);

    List<MaintenanceRequest> findTop5ByDeletedFalseOrderByCreatedAtDesc();

    Optional<MaintenanceRequest> findByIdAndDeletedFalse(Long id);

    Page<MaintenanceRequest> findBySubmittedByIdAndDeletedFalse(Long submittedById, Pageable pageable);

    List<MaintenanceRequest> findTop5BySubmittedByIdAndDeletedFalseOrderByCreatedAtDesc(Long submittedById);

    Page<MaintenanceRequest> findByAssignedToIdAndDeletedFalse(Long assignedToId, Pageable pageable);

    List<MaintenanceRequest> findTop5ByAssignedToIdAndDeletedFalseOrderByCreatedAtDesc(Long assignedToId);

    long countByDeletedFalse();

    long countByStatusAndDeletedFalse(MaintenanceStatus status);

    long countBySubmittedByIdAndStatusAndDeletedFalse(Long submittedById, MaintenanceStatus status);

    long countByAssignedToIdAndStatusAndDeletedFalse(Long assignedToId, MaintenanceStatus status);
}