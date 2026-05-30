package com.costat.backoffice.session;

import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

// Makes unannotated reference types in this repository non-null for nullness tooling;
// Optional still models missing results, while nullable values require explicit @Nullable.
@NullMarked
public interface SessionRepository extends JpaRepository<Session, UUID> {
    // Fetches the associated user with the session.
    @EntityGraph(attributePaths = "user")
    Optional<Session> findWithUserById(
            // Binds the session identifier query parameter.
            @Param("id") UUID id
    );

    // Uses a projection: instead of loading a full Session entity, this query selects only
    // the fields needed by authentication and authorization (session validity and user role)
    // and maps them directly to AuthenticatedSession. This keeps the auth path lightweight
    // and avoids extra lazy-loading of user data.
    @Query("""
            select new com.costat.backoffice.session.AuthenticatedSession(
                session.id,
                user.id,
                user.role,
                session.ttl,
                session.sessionState,
                session.createdAt
            )
            from Session session
            join session.user user
            where session.id = :id
            """)
    Optional<AuthenticatedSession> findAuthenticatedById(
            // Binds the session identifier query parameter.
            @Param("id") UUID id
    );
}
