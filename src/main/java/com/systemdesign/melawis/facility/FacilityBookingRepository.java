package com.systemdesign.melawis.facility;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacilityBookingRepository extends JpaRepository<FacilityBooking, Long> {

    Page<FacilityBooking> findByDeletedFalseOrderByCreatedAtDesc(Pageable pageable);

    Page<FacilityBooking> findByResidentIdAndDeletedFalseOrderByCreatedAtDesc(Long residentId, Pageable pageable);

    Optional<FacilityBooking> findByIdAndDeletedFalse(Long id);
}
