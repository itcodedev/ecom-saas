package com.itcodetech.ecom.payments.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name = "payment")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID orderId;
    @Column(nullable = false, length = 40)
    private String provider;
    private String providerPaymentId;
    @Column(nullable = false, length = 20)
    private String status; // pending, approved, refused, refunded
    @Column(nullable = false)
    private Integer amountCents;
    @Column(columnDefinition = "jsonb")
    private String payload;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
