package com.hana.giftshop.model;

import com.hana.giftshop.model.enums.WrapOption;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cart_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", nullable = false)
    private Cart cart;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity = 1;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private WrapOption wrapOption = WrapOption.NONE;

    private String personalizationText;
    private String personalizationImagePath;

    @Column(nullable = false)
    private boolean personalized = false;

    public long getLineTotal() {
        long base = product.getPrice() * quantity;
        long personFee = personalized ? product.getPersonalizationFee() * quantity : 0;
        long wrapFee = wrapOption != null ? wrapOption.getPrice() : 0;
        return base + personFee + wrapFee;
    }
}
