package com.systemdesign.melawis.user;

import com.systemdesign.melawis.common.exception.BadRequestException;
import com.systemdesign.melawis.common.exception.ConflictException;
import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.exception.ResourceNotFoundException;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.dto.ChangePasswordRequest;
import com.systemdesign.melawis.user.dto.CreateUserRequest;
import com.systemdesign.melawis.user.dto.UpdateUserRequest;
import com.systemdesign.melawis.user.dto.UserResponse;
import com.systemdesign.melawis.user.mapper.UserMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Business logic for user management.
 *
 * Security:
 * - Only ADMIN can use these methods.
 * - Passwords are hashed before saving.
 * - User entity is converted to UserResponse so passwordHash is never returned.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(CustomUserDetails currentUser, int page, int size) {
        ensureAdmin(currentUser);

        PageRequest pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("createdAt").descending());

        return userRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(UserMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        User user = getUserEntityById(userId);

        return UserMapper.toResponse(user);
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        String normalizedEmail = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("A user with this email already exists.");
        }

        User user = new User(
                trimValue(request.getName()),
                normalizedEmail,
                passwordEncoder.encode(request.getPassword()),
                request.getRole(),
                trimValue(request.getUnitNo()),
                trimValue(request.getPhoneNo()),
                AccountStatus.ACTIVE
        );

        User savedUser = userRepository.save(user);

        return UserMapper.toResponse(savedUser);
    }

    @Transactional
    public UserResponse updateUser(
            Long userId,
            UpdateUserRequest request,
            CustomUserDetails currentUser
    ) {
        ensureAdmin(currentUser);

        User user = getUserEntityById(userId);
        String normalizedEmail = normalizeEmail(request.getEmail());

        userRepository.findByEmail(normalizedEmail)
                .filter(existingUser -> !existingUser.getId().equals(userId))
                .ifPresent(existingUser -> {
                    throw new ConflictException("A user with this email already exists.");
                });

        preventUnsafeSelfUpdate(user, request, currentUser);

        user.setName(trimValue(request.getName()));
        user.setEmail(normalizedEmail);
        user.setRole(request.getRole());
        user.setUnitNo(trimValue(request.getUnitNo()));
        user.setPhoneNo(trimValue(request.getPhoneNo()));
        user.setAccountStatus(request.getAccountStatus());

        User updatedUser = userRepository.save(user);

        return UserMapper.toResponse(updatedUser);
    }

    @Transactional
    public UserResponse deactivateUser(Long userId, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        if (currentUser.getId().equals(userId)) {
            throw new BadRequestException("You cannot deactivate your own account.");
        }

        User user = getUserEntityById(userId);
        user.setAccountStatus(AccountStatus.INACTIVE);

        User updatedUser = userRepository.save(user);

        return UserMapper.toResponse(updatedUser);
    }

    @Transactional
    public UserResponse activateUser(Long userId, CustomUserDetails currentUser) {
        ensureAdmin(currentUser);

        User user = getUserEntityById(userId);
        user.setAccountStatus(AccountStatus.ACTIVE);

        User updatedUser = userRepository.save(user);

        return UserMapper.toResponse(updatedUser);
    }

    /**
     * Lets the authenticated user change their own password.
     * After a successful change the user's tokenVersion is incremented so any
     * other sessions (e.g. an old browser, a leaked token) are invalidated.
     */
    @Transactional
    public void changePassword(CustomUserDetails currentUser, ChangePasswordRequest request) {
        if (currentUser == null) {
            throw new ForbiddenException("Authentication is required.");
        }

        User user = getUserEntityById(currentUser.getId());

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect.");
        }

        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new BadRequestException("New password must be different from the current password.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        userRepository.incrementTokenVersion(user.getId());
    }

    private User getUserEntityById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
    }

    private void ensureAdmin(CustomUserDetails currentUser) {
        if (currentUser == null || currentUser.getUser().getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Only admin users can perform this action.");
        }
    }

    private void preventUnsafeSelfUpdate(
            User user,
            UpdateUserRequest request,
            CustomUserDetails currentUser
    ) {
        boolean isUpdatingOwnAccount = currentUser.getId().equals(user.getId());

        if (!isUpdatingOwnAccount) {
            return;
        }

        String requestedEmail = normalizeEmail(request.getEmail());

        if (!requestedEmail.equalsIgnoreCase(user.getEmail())) {
            throw new BadRequestException("You cannot change your own email from this endpoint.");
        }

        if (request.getRole() != user.getRole()) {
            throw new BadRequestException("You cannot change your own role.");
        }

        if (request.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("You cannot deactivate your own account.");
        }
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }

        return email.trim().toLowerCase();
    }

    private String trimValue(String value) {
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();

        return trimmedValue.isEmpty() ? null : trimmedValue;
    }
}