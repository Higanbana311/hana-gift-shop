package com.hana.giftshop.model;

import com.hana.giftshop.model.enums.WrapOption;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "order_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private long unitPrice;

    private long personalizationFee;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private WrapOption wrapOption = WrapOption.NONE;

    private String personalizationText;
    private String personalizationImagePath;

    public long getLineTotal() {
        return (unitPrice + personalizationFee) * quantity + (wrapOption != null ? wrapOption.getPrice() : 0);
    }
}
