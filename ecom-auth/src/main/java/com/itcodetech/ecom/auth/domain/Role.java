package com.itcodetech.ecom.auth.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity @Table(name = "role")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;
    @Column(nullable = false, unique = true, length = 40)
    private String name;
}
