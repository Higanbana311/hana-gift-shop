package com.hana.giftshop.controller;

import com.hana.giftshop.model.User;
import com.hana.giftshop.model.enums.WrapOption;
import com.hana.giftshop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    @GetMapping
    public String view(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = getUser(ud);
        model.addAttribute("cart", cartService.getOrCreateCart(user));
        return "cart/view";
    }

    @PostMapping("/add")
    public String add(@AuthenticationPrincipal UserDetails ud,
                      @RequestParam Long productId,
                      @RequestParam(defaultValue = "1") int quantity,
                      @RequestParam(defaultValue = "false") boolean personalized,
                      @RequestParam(required = false) String personalizationText,
                      @RequestParam(required = false) MultipartFile personalizationImage,
                      @RequestParam(defaultValue = "NONE") WrapOption wrapOption,
                      RedirectAttributes ra) {
        try {
            User user = getUser(ud);
            cartService.addItem(user, productId, quantity, personalized,
                    personalizationText, personalizationImage, wrapOption);
            ra.addFlashAttribute("success", "Đã thêm vào giỏ hàng!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/update/{itemId}")
    public String update(@AuthenticationPrincipal UserDetails ud,
                         @PathVariable Long itemId,
                         @RequestParam int quantity,
                         RedirectAttributes ra) {
        cartService.updateQuantity(getUser(ud), itemId, quantity);
        ra.addFlashAttribute("success", "Đã cập nhật giỏ hàng");
        return "redirect:/cart";
    }

    @PostMapping("/remove/{itemId}")
    public String remove(@AuthenticationPrincipal UserDetails ud,
                         @PathVariable Long itemId,
                         RedirectAttributes ra) {
        cartService.removeItem(getUser(ud), itemId);
        ra.addFlashAttribute("success", "Đã xóa sản phẩm khỏi giỏ hàng");
        return "redirect:/cart";
    }

    private User getUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername()).orElseThrow();
    }
}
