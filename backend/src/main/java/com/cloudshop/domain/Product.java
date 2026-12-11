package com.cloudshop.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock;

    /**
     * S3 object key of the original image in the private bucket (uploads/products/{id}/...).
     * The thumbnail key is derived from it (ImageKeys.thumbnailKey); URLs are presigned per response.
     */
    @Column(length = 300)
    private String imageKey;

    @ManyToOne(optional = false)
    private Category category;

    @Column(nullable = false)
    private boolean active = true;

    private Instant createdAt = Instant.now();

    /** Optimistic locking: two orders cannot both take the last item. */
    @Version
    private Long version;
}
