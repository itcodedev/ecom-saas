package com.itcodetech.ecom.catalog.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity @Table(name = "category")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(nullable = false)
    private UUID tenantId;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 140)
    private String slug;
    private UUID parentId;
    @Builder.Default
    private Integer position = 0;
    @Builder.Default
    private Boolean active = true;
    @Builder.Default
    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist void pre() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (active == null) active = true;
        if (position == null) position = 0;
    }
}
