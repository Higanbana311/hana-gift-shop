package com.hana.giftshop.repository;

import com.hana.giftshop.model.Category;
import com.hana.giftshop.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(String slug);

    Page<Product> findByCategoryAndActiveTrue(Category category, Pageable pageable);

    Page<Product> findByActiveTrue(Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.price <= :maxPrice")
    Page<Product> findByPriceLessThanEqual(@Param("maxPrice") long maxPrice, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.active = true AND " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Product> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.active = true AND p.category = :category AND p.price <= :maxPrice")
    Page<Product> findByCategoryAndMaxPrice(@Param("category") Category category,
                                             @Param("maxPrice") long maxPrice, Pageable pageable);

    List<Product> findTop8ByActiveTrueOrderByIdDesc();

    @Query("SELECT p FROM Product p WHERE " +
           "(:categoryId IS NULL OR p.category.id = :categoryId) AND " +
           "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.price <= :maxPrice) AND " +
           "(:minStock IS NULL OR p.stock >= :minStock) AND " +
           "(:maxStock IS NULL OR p.stock <= :maxStock) AND " +
           "(:personalization IS NULL OR p.allowPersonalization = :personalization) AND " +
           "(:active IS NULL OR p.active = :active)")
    Page<Product> filterForAdmin(@Param("categoryId") Long categoryId,
                                 @Param("minPrice") Long minPrice,
                                 @Param("maxPrice") Long maxPrice,
                                 @Param("minStock") Integer minStock,
                                 @Param("maxStock") Integer maxStock,
                                 @Param("personalization") Boolean personalization,
                                 @Param("active") Boolean active,
                                 Pageable pageable);
}
