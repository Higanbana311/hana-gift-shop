package com.hana.giftshop.controller;

import com.hana.giftshop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProductService productService;
    private final PromotionService promotionService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("banners", promotionService.getActiveBanners());
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("newArrivals", productService.getNewArrivals());
        return "index";
    }
}
