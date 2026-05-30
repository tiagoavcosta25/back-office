package com.costat.backoffice.client;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

// Marks this type as a persistence entity.
@Entity
// Maps this entity to the clients table.
@Table(name = "clients")
public class Client {

    // Marks the primary key.
    @Id
    // Generates identifiers as UUID values.
    @GeneratedValue(strategy = GenerationType.UUID)
    // Maps the required identifier column.
    @Column(name = "id", nullable = false)
    private UUID id;

    // Maps the required client name.
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    // Maps the required client email.
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    // Maps the creation timestamp.
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Maps the update timestamp.
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    protected Client() {}

    public Client(String name, String email) {
        this.name = name;
        this.email = email;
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

    public void changeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        this.email = email;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
