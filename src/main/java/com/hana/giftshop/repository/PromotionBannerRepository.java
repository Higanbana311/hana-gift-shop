package com.hana.giftshop.repository;

import com.hana.giftshop.model.PromotionBanner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.util.List;

public interface PromotionBannerRepository extends JpaRepository<PromotionBanner, Long> {

    @Query("SELECT b FROM PromotionBanner b WHERE b.active = true AND b.startDate <= :today AND b.endDate >= :today ORDER BY b.displayOrder ASC")
    List<PromotionBanner> findActivebanners(LocalDate today);

    List<PromotionBanner> findAllByOrderByDisplayOrderAsc();
}
