package com.systemdesign.melawis.houserule;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for house_rules table.
 */
public interface HouseRuleRepository extends JpaRepository<HouseRule, Long> {

    @EntityGraph(attributePaths = {"postedBy"})
    Page<HouseRule> findByDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = {"postedBy"})
    List<HouseRule> findTop5ByDeletedFalseOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"postedBy"})
    Optional<HouseRule> findByIdAndDeletedFalse(Long id);

    long countByDeletedFalse();
}