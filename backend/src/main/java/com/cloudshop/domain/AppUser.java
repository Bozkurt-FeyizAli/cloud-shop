package com.cloudshop.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/** A shopper. Created on first API call from the Entra token (no passwords stored here). */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Entra object id ("oid" claim): stable per user and tenant. */
    @Column(nullable = false, unique = true, length = 64)
    private String entraOid;

    private String email;
    private String displayName;
    private Instant createdAt = Instant.now();
}
