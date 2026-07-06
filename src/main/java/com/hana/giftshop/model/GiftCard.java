package com.hana.giftshop.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "gift_cards")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GiftCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private long originalValue;

    @Column(nullable = false)
    private long balance;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchased_by")
    private User purchasedBy;

    private LocalDateTime purchasedAt;
    private LocalDateTime expiryDate;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    /** true khi đã thanh toán thành công. Gift Card chưa thanh toán không thể sử dụng. */
    @Builder.Default
    @Column(nullable = false)
    private boolean paid = false;

    private String vnpayTransactionId;

    public boolean isExpired() {
        return expiryDate != null && LocalDateTime.now().isAfter(expiryDate);
    }

    public boolean canUse() {
        return paid && active && !isExpired() && balance > 0;
    }
}
