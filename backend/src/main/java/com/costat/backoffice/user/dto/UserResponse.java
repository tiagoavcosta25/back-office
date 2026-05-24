package com.costat.backoffice.user.dto;

import com.costat.backoffice.user.UserType;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        UserType userType,
        String name,
        String email,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
