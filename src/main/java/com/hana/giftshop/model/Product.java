package com.hana.giftshop.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String description;

    @Column(nullable = false)
    private long price;

    private long minPrice;
    private long maxPrice;

    private String imageUrl;

    @Column(nullable = false)
    private boolean allowPersonalization = false;

    private long personalizationFee = 30000;

    @Builder.Default
    @Column(nullable = false)
    private int stock = 100;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    private String personalizationNote;
}
