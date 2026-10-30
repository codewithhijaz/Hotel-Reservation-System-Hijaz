package com.example.hotelreservation.dto;

import com.example.hotelreservation.model.Role;
import com.example.hotelreservation.model.UserAccount;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        Role role,
        boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime lastLoginAt
) {
    public static UserResponse fromEntity(UserAccount account) {
        if (account == null) {
            return null;
        }
        return new UserResponse(
                account.getId(),
                account.getUsername(),
                account.getEmail(),
                account.getRole(),
                account.isEnabled(),
                account.getCreatedAt(),
                account.getUpdatedAt(),
                account.getLastLoginAt()
        );
    }
}
