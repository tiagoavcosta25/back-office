package com.costat.backoffice.user;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

// Marks this type as a persistence entity.
@Entity
// Maps this entity to the users table.
@Table(name = "users")
public class User {

    // Marks the primary key.
    @Id
    // Generates identifiers as UUID values.
    @GeneratedValue(strategy = GenerationType.UUID)
    // Maps the required identifier column.
    @Column(name = "id", nullable = false)
    private UUID id;

    // Persists the role by its string value.
    @Enumerated(EnumType.STRING)
    // Uses Hibernate's named-enum JDBC handling.
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    // Maps the required database role enum.
    @Column(name = "role", nullable = false, columnDefinition = "user_role")
    private UserRole role;

    // Maps the required user name.
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    // Maps the required user email.
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    // Maps the required password hash.
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash; // Needed?

    // Maps the creation timestamp.
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Maps the update timestamp.
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected User() {}

    public User(final UserRole role, final String name, final String email, final String passwordHash) {
        this.role = role;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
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

    public void changeName(String name) {
        this.name = name;
    }

    public void changeRole(UserRole role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }

        this.role = role;
    }

    public void changeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        this.email = email;
    }

    public void changePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }

        this.passwordHash = passwordHash;
    }

    public UUID getId() {
        return id;
    }

    public UserRole getRole() {
        return role;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
