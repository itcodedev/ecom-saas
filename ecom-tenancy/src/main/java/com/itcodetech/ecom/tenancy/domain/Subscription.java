package com.itcodetech.ecom.tenancy.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name = "subscription")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Subscription {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID tenantId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="plan_id", nullable = false)
    private Plan plan;

    @Column(nullable = false, length = 20)
    private String status; // active, past_due, canceled

    @Column(nullable = false, length = 40)
    private String provider; // mercadopago/stripe

    private String providerCustomerId;
    private String providerSubscriptionId;

    @CreationTimestamp
    @Column(name = "started_at", nullable = false, updatable = false)
    private LocalDateTime startedAt;

    @Column(name = "current_period_end")
    private LocalDateTime currentPeriodEnd;

    @PrePersist
    void prePersist() {
        if (status == null) status = "active";
        if (provider == null) provider = "mercadopago";
        if (startedAt == null) startedAt = LocalDateTime.now(); // fallback
    }
}
