package com.costat.backoffice.session.dto;

import java.time.LocalDateTime;

public record SessionResponse(
        String id,
        int ttl,
        LocalDateTime createdAt,
        SessionUserResponse user
) {
}
