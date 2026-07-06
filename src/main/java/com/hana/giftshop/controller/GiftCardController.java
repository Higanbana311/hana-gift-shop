package com.hana.giftshop.controller;

import com.hana.giftshop.model.GiftCard;
import com.hana.giftshop.model.User;
import com.hana.giftshop.service.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/gift-cards")
@RequiredArgsConstructor
public class GiftCardController {

    private final GiftCardService giftCardService;
    private final UserService userService;
    private final PaymentService paymentService;

    @GetMapping
    public String page(Model model) {
        model.addAttribute("denominations", GiftCardService.DENOMINATIONS);
        return "giftcard/index";
    }

    @PostMapping("/purchase")
    public String purchase(@AuthenticationPrincipal UserDetails ud,
                            @RequestParam long value,
                            @RequestParam(defaultValue = "QR") String paymentMethod,
                            HttpServletRequest request,
                            RedirectAttributes ra) {
        try {
            User user = userService.findByEmail(ud.getUsername()).orElseThrow();
            // Tạo thẻ ở trạng thái chưa thanh toán, chuyển sang cổng thanh toán.
            GiftCard card = giftCardService.createPending(user, value);
            if ("VNPAY".equals(paymentMethod)) {
                return "redirect:" + paymentService.createGiftCardVNPayUrl(card, request);
            }
            // Mặc định: QR
            return "redirect:/payment/qr?type=GIFTCARD&id=" + card.getId();
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/gift-cards";
        }
    }

    @GetMapping("/check")
    public String check(@RequestParam(required = false) String code, Model model) {
        if (code != null && !code.isBlank()) {
            giftCardService.findByCode(code).ifPresentOrElse(
                    card -> model.addAttribute("card", card),
                    () -> model.addAttribute("error", "Không tìm thấy mã Gift Card")
            );
        }
        model.addAttribute("denominations", GiftCardService.DENOMINATIONS);
        return "giftcard/index";
    }
}
