package com.hana.giftshop.controller;

import com.hana.giftshop.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public String list(@RequestParam(required = false) String category,
                       @RequestParam(required = false) Long maxPrice,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("products", productService.getProducts(category, maxPrice, keyword, page));
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedMaxPrice", maxPrice);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        return "products/list";
    }

    @GetMapping("/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        return productService.getProductBySlug(slug)
                .map(product -> {
                    model.addAttribute("product", product);
                    model.addAttribute("categories", productService.getAllCategories());
                    return "products/detail";
                })
                .orElse("redirect:/products");
    }
}
