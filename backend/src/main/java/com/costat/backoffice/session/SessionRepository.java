package com.costat.backoffice.session;

import org.jspecify.annotations.NullMarked;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

@NullMarked
public interface SessionRepository extends JpaRepository<Session, UUID> {
    @Override
    @EntityGraph(attributePaths = "user")
    Optional<Session> findById(UUID id);
}
