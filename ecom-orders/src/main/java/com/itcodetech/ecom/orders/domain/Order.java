package com.itcodetech.ecom.orders.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name = "order")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private UUID tenantId;
    private UUID customerId;
    @Column(nullable = false, length = 20)
    private String status; // created, paid, shipped, delivered, canceled
    @Column(nullable = false)
    private Integer totalCents;
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
