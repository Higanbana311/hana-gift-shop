package com.hana.giftshop.controller;

import com.hana.giftshop.model.*;
import com.hana.giftshop.model.enums.OrderStatus;
import com.hana.giftshop.model.enums.UserRole;
import com.hana.giftshop.repository.CategoryRepository;
import com.hana.giftshop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;
    private final OrderService orderService;
    private final PromotionService promotionService;
    private final UserService userService;
    private final VoucherService voucherService;
    private final CategoryRepository categoryRepository;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("orders", orderService.getAllOrders(0));
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/dashboard";
    }

    // --- Products ---
    @GetMapping("/products")
    public String products(@RequestParam(required = false) Long categoryId,
                           @RequestParam(required = false) Long minPrice,
                           @RequestParam(required = false) Long maxPrice,
                           @RequestParam(required = false) String stockStatus,
                           @RequestParam(required = false) Boolean personalization,
                           @RequestParam(required = false) String status,
                           @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("products", productService.filterProductsForAdmin(
                categoryId, minPrice, maxPrice, stockStatus, personalization, status, page));
        model.addAttribute("categories", productService.getAllCategories());
        // giữ lại giá trị filter để hiển thị lại trên form + phân trang
        model.addAttribute("fCategoryId", categoryId);
        model.addAttribute("fMinPrice", minPrice);
        model.addAttribute("fMaxPrice", maxPrice);
        model.addAttribute("fStockStatus", stockStatus);
        model.addAttribute("fPersonalization", personalization);
        model.addAttribute("fStatus", status);
        return "admin/products";
    }

    @GetMapping("/products/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/product-form";
    }

    @GetMapping("/products/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        productService.getProductById(id).ifPresent(p -> model.addAttribute("product", p));
        model.addAttribute("categories", productService.getAllCategories());
        return "admin/product-form";
    }

    @PostMapping("/products/save")
    public String saveProduct(@ModelAttribute Product product,
                               @RequestParam Long categoryId,
                               RedirectAttributes ra) {
        categoryRepository.findById(categoryId).ifPresent(product::setCategory);
        if (product.getId() != null) {
            productService.getProductById(product.getId()).ifPresent(existing -> {
                if (product.getSlug() == null || product.getSlug().isBlank()) {
                    product.setSlug(existing.getSlug());
                }
            });
        }
        if (product.getSlug() == null || product.getSlug().isBlank()) {
            product.setSlug(product.getName().toLowerCase()
                    .replaceAll("[^a-z0-9\\s-]", "")
                    .replaceAll("\\s+", "-") + "-" + System.currentTimeMillis());
        }
        productService.save(product);
        ra.addFlashAttribute("success", "Lưu sản phẩm thành công");
        return "redirect:/admin/products";
    }

    @PostMapping("/products/toggle/{id}")
    public String toggleProduct(@PathVariable Long id, RedirectAttributes ra) {
        productService.toggleActive(id);
        ra.addFlashAttribute("success", "Đã cập nhật trạng thái sản phẩm");
        return "redirect:/admin/products";
    }

    // --- Orders ---
    @GetMapping("/orders")
    public String orders(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("orders", orderService.getAllOrders(page));
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                     @RequestParam OrderStatus status,
                                     RedirectAttributes ra) {
        orderService.updateStatus(id, status);
        ra.addFlashAttribute("success", "Đã cập nhật trạng thái đơn hàng");
        return "redirect:/admin/orders";
    }

    // --- Users ---
    @GetMapping("/users")
    public String users(@RequestParam(defaultValue = "") String keyword,
                        @RequestParam(defaultValue = "") String role,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        model.addAttribute("users", userService.getAllUsers(keyword, role, page));
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        model.addAttribute("totalUsers", userService.countByRole(UserRole.USER));
        model.addAttribute("totalAdmins", userService.countByRole(UserRole.ADMIN));
        return "admin/users";
    }

    @PostMapping("/users/toggle-vip/{id}")
    public String toggleVip(@PathVariable Long id, RedirectAttributes ra) {
        userService.toggleVip(id);
        ra.addFlashAttribute("success", "Đã cập nhật trạng thái VIP");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/toggle-role/{id}")
    public String toggleRole(@PathVariable Long id, RedirectAttributes ra) {
        userService.toggleRole(id);
        ra.addFlashAttribute("success", "Đã cập nhật vai trò");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/reset-password/{id}")
    public String resetPassword(@PathVariable Long id,
                                @RequestParam String newPassword,
                                RedirectAttributes ra) {
        if (newPassword == null || newPassword.length() < 6) {
            ra.addFlashAttribute("error", "Mật khẩu phải có ít nhất 6 ký tự");
            return "redirect:/admin/users";
        }
        userService.resetPassword(id, newPassword);
        ra.addFlashAttribute("success", "Đã đặt lại mật khẩu");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.deleteUser(id);
        ra.addFlashAttribute("success", "Đã xóa người dùng");
        return "redirect:/admin/users";
    }

    // --- Promotions ---
    @GetMapping("/promotions")
    public String promotions(Model model) {
        model.addAttribute("banners", promotionService.getAllBanners());
        return "admin/promotions";
    }

    @PostMapping("/promotions/save")
    public String savePromotion(@RequestParam String title,
                                 @RequestParam String subtitle,
                                 @RequestParam int discountPercent,
                                 @RequestParam(required = false) String voucherCode,
                                 @RequestParam String startDate,
                                 @RequestParam String endDate,
                                 @RequestParam(defaultValue = "0") int displayOrder,
                                 RedirectAttributes ra) {
        LocalDate end = LocalDate.parse(endDate);
        PromotionBanner banner = PromotionBanner.builder()
                .title(title)
                .subtitle(subtitle)
                .discountPercent(discountPercent)
                .voucherCode(voucherCode)
                .startDate(LocalDate.parse(startDate))
                .endDate(end)
                .displayOrder(displayOrder)
                .active(true)
                .build();
        promotionService.save(banner);

        // Tạo voucher thật để mã hiển thị trên banner dùng được ở bước thanh toán
        if (voucherCode != null && !voucherCode.isBlank()) {
            voucherService.createOrUpdatePromoVoucher(voucherCode, discountPercent, end.atTime(23, 59, 59));
        }

        ra.addFlashAttribute("success", "Đã lưu chương trình khuyến mãi");
        return "redirect:/admin/promotions";
    }

    @PostMapping("/promotions/delete/{id}")
    public String deletePromotion(@PathVariable Long id, RedirectAttributes ra) {
        promotionService.delete(id);
        ra.addFlashAttribute("success", "Đã xóa banner");
        return "redirect:/admin/promotions";
    }
}
