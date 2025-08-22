package com.itcodetech.ecom.tenancy.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity @Table(name = "plan")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Plan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false)
    private Integer priceCents;

    @Column(nullable = false, length = 10)
    private String currency = "BRL";

    @Column(columnDefinition = "jsonb")
    private String limits;

    @Column(nullable = false)
    private Boolean active = true;
}
