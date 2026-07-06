package com.hana.giftshop.controller;

import com.hana.giftshop.model.User;
import com.hana.giftshop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    @GetMapping
    public String myOrders(@AuthenticationPrincipal UserDetails ud, Model model) {
        User user = userService.findByEmail(ud.getUsername()).orElseThrow();
        model.addAttribute("orders", orderService.getOrdersByUser(user));
        model.addAttribute("user", user);
        return "order/history";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails ud,
                               Model model) {
        User user = userService.findByEmail(ud.getUsername()).orElseThrow();
        return orderService.findById(id)
                .filter(o -> o.getUser().getId().equals(user.getId()))
                .map(order -> {
                    model.addAttribute("order", order);
                    return "order/detail";
                })
                .orElse("redirect:/orders");
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails ud,
                              RedirectAttributes ra) {
        User user = userService.findByEmail(ud.getUsername()).orElseThrow();
        try {
            orderService.cancelOrder(id, user);
            ra.addFlashAttribute("success", "Đã hủy đơn hàng. Voucher/Gift Card (nếu có) đã được hoàn lại.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}
