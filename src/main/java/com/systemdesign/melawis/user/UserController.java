package com.systemdesign.melawis.user;

import com.systemdesign.melawis.common.exception.ForbiddenException;
import com.systemdesign.melawis.common.response.ApiResponse;
import com.systemdesign.melawis.security.CustomUserDetails;
import com.systemdesign.melawis.user.dto.ChangePasswordRequest;
import com.systemdesign.melawis.user.dto.CreateUserRequest;
import com.systemdesign.melawis.user.dto.UpdateUserRequest;
import com.systemdesign.melawis.user.dto.UserResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Admin user management APIs.
 *
 * These endpoints require JWT authentication.
 * UserService also checks that the current user is ADMIN.
 *
 * Pagination:
 * - page must be >= 0
 * - size must be between 1 and 100
 * Validated at the controller level so invalid params return a clean 400
 * before reaching the service or database.
 */
@Validated
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or greater.") int page,
            @RequestParam(defaultValue = "20") @Min(value = 1, message = "Size must be at least 1.") @Max(value = 100, message = "Size must not exceed 100.") int size,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        Page<UserResponse> response = userService.getAllUsers(currentUser, page, size);

        return ResponseEntity.ok(
                ApiResponse.success("Users retrieved successfully.", response)
        );
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        UserResponse response = userService.getUserById(userId, currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("User retrieved successfully.", response)
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        UserResponse response = userService.createUser(request, currentUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("User created successfully.", response)
        );
    }

    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        UserResponse response = userService.updateUser(userId, request, currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("User updated successfully.", response)
        );
    }

    @PatchMapping("/{userId}/deactivate")
    public ResponseEntity<ApiResponse<UserResponse>> deactivateUser(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        UserResponse response = userService.deactivateUser(userId, currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("User deactivated successfully.", response)
        );
    }

    @PatchMapping("/{userId}/activate")
    public ResponseEntity<ApiResponse<UserResponse>> activateUser(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        UserResponse response = userService.activateUser(userId, currentUser);

        return ResponseEntity.ok(
                ApiResponse.success("User activated successfully.", response)
        );
    }

    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changeMyPassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication
    ) {
        CustomUserDetails currentUser = getCurrentUser(authentication);
        userService.changePassword(currentUser, request);

        return ResponseEntity.ok(
                ApiResponse.success("Password changed successfully. Please sign in again on other devices.")
        );
    }

    private CustomUserDetails getCurrentUser(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new ForbiddenException("Authentication is required.");
        }

        return currentUser;
    }
}