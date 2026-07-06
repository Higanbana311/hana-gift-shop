package com.hana.giftshop.repository;

import com.hana.giftshop.model.User;
import com.hana.giftshop.model.Voucher;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    Optional<Voucher> findByCode(String code);
    List<Voucher> findByTargetUserAndBirthdayVoucherTrue(User user);
}
