package com.hana.giftshop.service;

import com.hana.giftshop.model.Category;
import com.hana.giftshop.model.Product;
import com.hana.giftshop.repository.CategoryRepository;
import com.hana.giftshop.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAsc();
    }

    public Optional<Category> getCategoryBySlug(String slug) {
        return categoryRepository.findBySlug(slug);
    }

    public Optional<Product> getProductBySlug(String slug) {
        return productRepository.findBySlug(slug);
    }

    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    public Page<Product> getProducts(String categorySlug, Long maxPrice, String keyword, int page) {
        Pageable pageable = PageRequest.of(page, 12, Sort.by("id").descending());

        if (keyword != null && !keyword.isBlank()) {
            return productRepository.searchByKeyword(keyword.trim(), pageable);
        }

        if (categorySlug != null && !categorySlug.isBlank()) {
            Category cat = categoryRepository.findBySlug(categorySlug).orElse(null);
            if (cat != null) {
                if (maxPrice != null && maxPrice > 0) {
                    return productRepository.findByCategoryAndMaxPrice(cat, maxPrice, pageable);
                }
                return productRepository.findByCategoryAndActiveTrue(cat, pageable);
            }
        }

        if (maxPrice != null && maxPrice > 0) {
            return productRepository.findByPriceLessThanEqual(maxPrice, pageable);
        }

        return productRepository.findByActiveTrue(pageable);
    }

    public List<Product> getNewArrivals() {
        return productRepository.findTop8ByActiveTrueOrderByIdDesc();
    }

    @Transactional
    public Product save(Product product) {
        return productRepository.save(product);
    }

    public Page<Product> getAllProductsForAdmin(int page) {
        Pageable pageable = PageRequest.of(page, 20, Sort.by("id").descending());
        return productRepository.findAll(pageable);
    }

    /**
     * Multi-filter cho trang quản lý sản phẩm. Tham số null = không lọc theo tiêu chí đó.
     * @param stockStatus "in" (>10), "low" (1-10), "out" (=0), null/blank = tất cả
     * @param personalization true/false, null = tất cả
     * @param status "active"/"hidden", null/blank = tất cả
     */
    public Page<Product> filterProductsForAdmin(Long categoryId, Long minPrice, Long maxPrice,
                                                String stockStatus, Boolean personalization,
                                                String status, int page) {
        Pageable pageable = PageRequest.of(page, 20, Sort.by("id").descending());

        if (categoryId != null && categoryId <= 0) categoryId = null;
        if (minPrice != null && minPrice <= 0) minPrice = null;
        if (maxPrice != null && maxPrice <= 0) maxPrice = null;

        Integer minStock = null, maxStock = null;
        if (stockStatus != null) {
            switch (stockStatus) {
                case "in"  -> minStock = 11;
                case "low" -> { minStock = 1; maxStock = 10; }
                case "out" -> maxStock = 0;
                default    -> { /* tất cả */ }
            }
        }

        Boolean active = null;
        if ("active".equals(status)) active = true;
        else if ("hidden".equals(status)) active = false;

        return productRepository.filterForAdmin(categoryId, minPrice, maxPrice,
                minStock, maxStock, personalization, active, pageable);
    }

    @Transactional
    public void delete(Long id) {
        productRepository.findById(id).ifPresent(p -> {
            p.setActive(false);
            productRepository.save(p);
        });
    }

    @Transactional
    public void toggleActive(Long id) {
        productRepository.findById(id).ifPresent(p -> {
            p.setActive(!p.isActive());
            productRepository.save(p);
        });
    }
}
