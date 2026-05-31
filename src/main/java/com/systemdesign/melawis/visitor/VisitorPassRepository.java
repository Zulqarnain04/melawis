package com.systemdesign.melawis.visitor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VisitorPassRepository extends JpaRepository<VisitorPass, Long> {

    Page<VisitorPass> findByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    Page<VisitorPass> findByResidentIdAndDeletedFalseOrderByVisitDateDescCreatedAtDesc(Long residentId, Pageable pageable);

    Optional<VisitorPass> findByIdAndDeletedFalse(Long id);
}
