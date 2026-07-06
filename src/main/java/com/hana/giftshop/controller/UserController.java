package com.hana.giftshop.controller;

import com.hana.giftshop.model.User;
import com.hana.giftshop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "user/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "user/register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String email,
                            @RequestParam String password,
                            @RequestParam String fullName,
                            @RequestParam(required = false) String phone,
                            RedirectAttributes ra) {
        try {
            userService.register(email, password, fullName, phone);
            ra.addFlashAttribute("success", "Đăng ký thành công! Vui lòng đăng nhập.");
            return "redirect:/login";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails ud, Model model) {
        userService.findByEmail(ud.getUsername()).ifPresent(u -> model.addAttribute("user", u));
        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@AuthenticationPrincipal UserDetails ud,
                                 @RequestParam String fullName,
                                 @RequestParam(required = false) String phone,
                                 @RequestParam(required = false) String birthDate,
                                 RedirectAttributes ra) {
        userService.findByEmail(ud.getUsername()).ifPresent(user -> {
            user.setFullName(fullName);
            user.setPhone(phone);
            if (birthDate != null && !birthDate.isBlank()) {
                user.setBirthDate(LocalDate.parse(birthDate));
            }
            userService.updateProfile(user);
        });
        ra.addFlashAttribute("success", "Cập nhật thông tin thành công!");
        return "redirect:/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(@AuthenticationPrincipal UserDetails ud,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes ra) {
        try {
            if (!newPassword.equals(confirmPassword)) {
                throw new IllegalArgumentException("Xác nhận mật khẩu không khớp");
            }
            userService.changePassword(ud.getUsername(), currentPassword, newPassword);
            ra.addFlashAttribute("success", "Đổi mật khẩu thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }
}
