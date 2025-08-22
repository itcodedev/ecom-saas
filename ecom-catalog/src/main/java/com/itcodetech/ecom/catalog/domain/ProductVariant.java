package com.itcodetech.ecom.catalog.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "product_variant")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(nullable = false)
    private UUID tenantId;
    @Column(nullable = false)
    private UUID productId;

    @Column(nullable = false, length = 64)
    private String sku;
    @Column(nullable = false)
    private Integer priceCents;
    @Builder.Default @Column(nullable = false, length = 3)
    private String currency = "BRL";
    @Builder.Default @Column(nullable = false)
    private Integer stockQty = 0;
    @Builder.Default
    private Boolean active = true;

    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist void pre() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (active == null) active = true;
        if (currency == null) currency = "BRL";
        if (stockQty == null) stockQty = 0;
    }
}
