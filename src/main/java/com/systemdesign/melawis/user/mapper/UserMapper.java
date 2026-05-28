package com.systemdesign.melawis.user.mapper;

import com.systemdesign.melawis.user.User;
import com.systemdesign.melawis.user.dto.UserResponse;

/**
 * Converts User entity to safe UserResponse DTO.
 */
public class UserMapper {

    private UserMapper() {
        // Utility class. No object creation needed.
    }

    public static UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getUnitNo(),
                user.getPhoneNo(),
                user.getAccountStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}