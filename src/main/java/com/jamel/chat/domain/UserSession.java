package com.jamel.chat.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "user_sessions")
@Data
public class UserSession {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, unique = true)
    private String jti;

    @Column(nullable = false)
    private String deviceId;

    private String deviceName;
    private String ipAddress;
    private String userAgent;

    private Instant createdAt;
    private Instant lastSeenAt;

    private boolean revoked;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        lastSeenAt = createdAt;
        revoked = false;
    }
}

