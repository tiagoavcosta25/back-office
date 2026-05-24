package com.costat.backoffice.session;

import com.costat.backoffice.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "sessions")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Positive
    @Column(name = "ttl", nullable = false)
    private int ttl;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "state", nullable = false, columnDefinition = "session_state")
    private SessionState sessionState;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected Session() {
    }

    public Session(final User user, final int ttl, final SessionState sessionState) {
        this.user = user;
        this.ttl = ttl;
        this.sessionState = sessionState;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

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
