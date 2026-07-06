package com.hana.giftshop.service;

import com.hana.giftshop.model.GiftCard;
import com.hana.giftshop.model.User;
import com.hana.giftshop.repository.GiftCardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GiftCardService {

    private final GiftCardRepository giftCardRepository;

    public static final long[] DENOMINATIONS = {100_000L, 200_000L, 500_000L};

    /**
     * Tạo Gift Card ở trạng thái CHƯA thanh toán (paid=false → chưa dùng được).
     * Thẻ chỉ có hiệu lực sau khi thanh toán thành công qua {@link #markPaid}.
     */
    @Transactional
    public GiftCard createPending(User buyer, long value) {
        if (!isValidDenomination(value)) {
            throw new IllegalArgumentException("Mệnh giá không hợp lệ");
        }
        String code = "HANA-" + UUID.randomUUID().toString().toUpperCase().replace("-", "").substring(0, 12);
        GiftCard card = GiftCard.builder()
                .code(code)
                .originalValue(value)
                .balance(value)
                .purchasedBy(buyer)
                .purchasedAt(LocalDateTime.now())
                .expiryDate(LocalDateTime.now().plusYears(1))
                .active(true)
                .paid(false)
                .build();
        return giftCardRepository.save(card);
    }

    /** Kích hoạt Gift Card sau khi thanh toán thành công. */
    @Transactional
    public GiftCard markPaid(Long cardId, String txnId) {
        GiftCard card = giftCardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Gift Card"));
        card.setPaid(true);
        card.setVnpayTransactionId(txnId);
        return giftCardRepository.save(card);
    }

    public Optional<GiftCard> findById(Long id) {
        return giftCardRepository.findById(id);
    }

    /** Xóa thẻ chưa thanh toán (khi thanh toán thất bại hoặc khách bỏ ngang). */
    @Transactional
    public void deleteIfUnpaid(Long cardId) {
        giftCardRepository.findById(cardId).ifPresent(card -> {
            if (!card.isPaid()) giftCardRepository.delete(card);
        });
    }

    public Optional<GiftCard> findByCode(String code) {
        return giftCardRepository.findByCode(code.toUpperCase().trim());
    }

    public long applyToOrder(GiftCard card, long orderAmount) {
        if (!card.canUse()) return 0;
        return Math.min(card.getBalance(), orderAmount);
    }

    @Transactional
    public void deductBalance(GiftCard card, long amount) {
        card.setBalance(card.getBalance() - amount);
        if (card.getBalance() <= 0) card.setActive(false);
        giftCardRepository.save(card);
    }

    /** Hoàn lại số dư đã trừ khi đơn hàng bị hủy. */
    @Transactional
    public void refundBalance(String code, long amount) {
        if (code == null || amount <= 0) return;
        findByCode(code).ifPresent(card -> {
            card.setBalance(card.getBalance() + amount);
            if (card.getBalance() > 0 && !card.isExpired()) card.setActive(true);
            giftCardRepository.save(card);
        });
    }

    private boolean isValidDenomination(long value) {
        for (long d : DENOMINATIONS) {
            if (d == value) return true;
        }
        return false;
    }
}
