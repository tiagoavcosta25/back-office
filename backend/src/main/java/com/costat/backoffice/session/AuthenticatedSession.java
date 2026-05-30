package com.costat.backoffice.session;

import com.costat.backoffice.user.UserRole;
import org.jspecify.annotations.NullMarked;

import java.time.LocalDateTime;
import java.util.UUID;

// Makes every unannotated reference type in this record non-null for nullness tooling;
// annotate an exceptional nullable component explicitly with @Nullable.
@NullMarked
public record AuthenticatedSession(
        UUID sessionId,
        UUID userId,
        UserRole userRole,
        int ttl,
        SessionState sessionState,
        LocalDateTime createdAt
) {
    public boolean isSessionValid() {
        return sessionState == SessionState.ACTIVE
                && createdAt.plusSeconds(ttl).isAfter(LocalDateTime.now());
    }
}
