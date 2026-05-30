package com.costat.backoffice.session;

import com.costat.backoffice.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

// Maps this domain object as a persistent entity.
@Entity
// Maps the entity to the sessions table.
@Table(name = "sessions")
public class Session {

    // Marks the primary key.
    @Id
    // Generates UUID primary keys.
    @GeneratedValue(strategy = GenerationType.UUID)
    // Maps the required identifier column.
    @Column(name = "id", nullable = false)
    private UUID id;

    // Loads the required owning user lazily.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // Maps the required user foreign key.
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Requires a positive session lifetime.
    @Positive
    // Maps the required session lifetime column.
    @Column(name = "ttl", nullable = false)
    private int ttl;

    // Persists the session state by enum name.
    @Enumerated(EnumType.STRING)
    // Uses Hibernate's named-enum JDBC handling.
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    // Maps the required PostgreSQL session-state column.
    @Column(name = "state", nullable = false, columnDefinition = "session_state")
    private SessionState sessionState;

    // Maps the creation timestamp column.
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Maps the update timestamp column.
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected Session() {
    }

    public Session(final User user, final int ttl, final SessionState sessionState) {
        this.user = user;
        this.ttl = ttl;
        this.sessionState = sessionState;
    }

    // Initializes timestamps before insertion.
    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    // Refreshes the update timestamp before modification.
    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isSessionValid() {
        return sessionState == SessionState.ACTIVE
                && createdAt.plusSeconds(ttl).isAfter(LocalDateTime.now());
    }

    public void invalidateSession() {
        this.sessionState = SessionState.EXPIRED;
    }

    public UUID getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public int getTtl() {
        return ttl;
    }

    public SessionState getSessionState() {
        return sessionState;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
