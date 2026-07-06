package com.hana.giftshop.service;

import com.hana.giftshop.model.PromotionBanner;
import com.hana.giftshop.repository.PromotionBannerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PromotionService {

    private final PromotionBannerRepository bannerRepository;

    public List<PromotionBanner> getActiveBanners() {
        return bannerRepository.findActivebanners(LocalDate.now());
    }

    public List<PromotionBanner> getAllBanners() {
        return bannerRepository.findAllByOrderByDisplayOrderAsc();
    }

    @Transactional
    public PromotionBanner save(PromotionBanner banner) {
        return bannerRepository.save(banner);
    }

    @Transactional
    public void delete(Long id) {
        bannerRepository.deleteById(id);
    }
}
