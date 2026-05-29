package com.systemdesign.melawis.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository for users table.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<User> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<User> findByAccountStatus(AccountStatus accountStatus);

    List<User> findByRoleAndAccountStatus(UserRole role, AccountStatus accountStatus);

    long countByRole(UserRole role);

    long countByAccountStatus(AccountStatus accountStatus);

    long countByRoleAndAccountStatus(UserRole role, AccountStatus accountStatus);

    /**
     * Atomically increments the user's tokenVersion, instantly invalidating
     * any outstanding JWTs they hold. Called on logout and password change.
     */
    @Modifying
    @Transactional
    @Query("update User u set u.tokenVersion = u.tokenVersion + 1 where u.id = :id")
    int incrementTokenVersion(@Param("id") Long id);
}