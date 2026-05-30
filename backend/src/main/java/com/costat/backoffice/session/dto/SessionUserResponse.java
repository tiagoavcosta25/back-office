package com.costat.backoffice.session.dto;

import com.costat.backoffice.user.UserRole;

import java.util.UUID;

public record SessionUserResponse(
        UUID id,
        String name,
        String email,
        UserRole role
) {
}
