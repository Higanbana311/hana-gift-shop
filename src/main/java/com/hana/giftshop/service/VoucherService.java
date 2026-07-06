package com.hana.giftshop.service;

import com.hana.giftshop.model.User;
import com.hana.giftshop.model.Voucher;
import com.hana.giftshop.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VoucherService {

    private final VoucherRepository voucherRepository;

    public Optional<Voucher> findByCode(String code) {
        return voucherRepository.findByCode(code.toUpperCase().trim());
    }

    public long calculateDiscount(Voucher voucher, long orderAmount) {
        if (!voucher.isValid()) return 0;
        if (orderAmount < voucher.getMinOrderAmount()) return 0;
        return orderAmount * voucher.getDiscountPercent() / 100;
    }

    @Transactional
    public void markUsed(Voucher voucher) {
        voucher.setUsedCount(voucher.getUsedCount() + 1);
        voucherRepository.save(voucher);
    }

    /** Hoàn lại lượt dùng voucher khi đơn hàng bị hủy. */
    @Transactional
    public void unmarkUsed(String code) {
        if (code == null || code.isBlank()) return;
        findByCode(code).ifPresent(v -> {
            if (v.getUsedCount() > 0) {
                v.setUsedCount(v.getUsedCount() - 1);
                voucherRepository.save(v);
            }
        });
    }

    /**
     * Tạo (hoặc cập nhật) voucher công khai đi kèm banner khuyến mãi, để mã hiển thị
     * trên banner thực sự dùng được ở bước thanh toán.
     */
    @Transactional
    public Voucher createOrUpdatePromoVoucher(String code, int discountPercent, LocalDateTime expiryDate) {
        if (code == null || code.isBlank()) return null;
        String normalized = code.toUpperCase().trim();
        Voucher voucher = voucherRepository.findByCode(normalized).orElseGet(Voucher::new);
        voucher.setCode(normalized);
        voucher.setDiscountPercent(discountPercent);
        voucher.setMinOrderAmount(0);
        voucher.setExpiryDate(expiryDate);
        voucher.setActive(true);
        voucher.setBirthdayVoucher(false);
        voucher.setTargetUser(null);
        voucher.setUsageLimit(Integer.MAX_VALUE);
        return voucherRepository.save(voucher);
    }

    @Transactional
    public Voucher createBirthdayVoucher(User user) {
        String code = "BIRTHDAY-" + user.getId() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Voucher voucher = Voucher.builder()
                .code(code)
                .discountPercent(10)
                .minOrderAmount(0)
                .expiryDate(LocalDateTime.now().plusDays(30))
                .active(true)
                .birthdayVoucher(true)
                .targetUser(user)
                .usageLimit(1)
                .usedCount(0)
                .build();
        return voucherRepository.save(voucher);
    }

    @Transactional
    public Voucher save(Voucher voucher) {
        return voucherRepository.save(voucher);
    }
}
