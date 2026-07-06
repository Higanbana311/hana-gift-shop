package com.hana.giftshop.controller;

import com.hana.giftshop.model.*;
import com.hana.giftshop.model.enums.PaymentMethod;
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
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutController {

    private final OrderService orderService;
    private final CartService cartService;
    private final PaymentService paymentService;
    private final UserService userService;
    private final VoucherService voucherService;
    private final GiftCardService giftCardService;

    private User getUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername()).orElseThrow();
    }

    @GetMapping
    public String checkoutPage(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = getUser(ud);
        Cart cart = cartService.getOrCreateCart(user);
        if (cart.getItems().isEmpty()) return "redirect:/cart";

        model.addAttribute("cart", cart);
        model.addAttribute("user", user);
        model.addAttribute("paymentMethods", PaymentMethod.values());
        return "checkout/index";
    }

    @PostMapping("/place-order")
    public String placeOrder(@AuthenticationPrincipal UserDetails ud,
                              @RequestParam String recipientName,
                              @RequestParam String recipientPhone,
                              @RequestParam String shippingAddress,
                              @RequestParam PaymentMethod paymentMethod,
                              @RequestParam(required = false) String voucherCode,
                              @RequestParam(required = false) String giftCardCode,
                              @RequestParam(required = false) String note,
                              HttpServletRequest request,
                              RedirectAttributes ra) {
        try {
            User user = getUser(ud);
            Order order = orderService.createOrder(user, recipientName, recipientPhone,
                    shippingAddress, paymentMethod, voucherCode, giftCardCode, note);

            // Đơn 0đ (Gift Card trả hết) → không cần qua cổng thanh toán
            if (order.getFinalAmount() == 0) {
                orderService.confirmPayment(order.getId(), "PAID-BY-GIFTCARD");
                return "redirect:/checkout/success?orderId=" + order.getId();
            }

            switch (paymentMethod) {
                case VNPAY -> {
                    return "redirect:" + paymentService.createVNPayUrl(order, request);
                }
                case QR -> {
                    return "redirect:/payment/qr?type=ORDER&id=" + order.getId();
                }
                default -> { // COD
                    orderService.confirmCODOrder(order.getId());
                    return "redirect:/checkout/success?orderId=" + order.getId();
                }
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/checkout";
        }
    }

    @GetMapping("/success")
    public String success(@RequestParam Long orderId, Model model) {
        orderService.findById(orderId).ifPresent(o -> model.addAttribute("order", o));
        return "checkout/success";
    }
}
