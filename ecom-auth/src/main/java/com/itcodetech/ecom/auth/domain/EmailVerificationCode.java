package com.itcodetech.ecom.auth.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name = "email_verification_code")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EmailVerificationCode {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false, length = 6)
    private String code; // 6 dígitos

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    @Builder.Default
    private int attempts = 0;

    @Column(nullable = false)
    private Integer maxAttempts = 5;

    private Instant usedAt;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public boolean expired() { return Instant.now().isAfter(expiresAt); }

    public boolean used() { return usedAt != null; }

    @PrePersist void pre() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
