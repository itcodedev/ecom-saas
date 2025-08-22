package com.itcodetech.ecom.catalog.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "product_image")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;
    @Column(nullable = false)
    private UUID tenantId;
    @Column(nullable = false)
    private UUID productId;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;
    @Builder.Default
    @Column(nullable = false)
    private Integer position = 0;
}
