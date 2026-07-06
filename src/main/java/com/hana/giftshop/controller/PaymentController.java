package com.hana.giftshop.controller;

import com.hana.giftshop.model.GiftCard;
import com.hana.giftshop.model.Order;
import com.hana.giftshop.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderService orderService;
    private final GiftCardService giftCardService;

    // ============================ VNPay ============================

    @GetMapping("/vnpay-return")
    public String vnpayReturn(@RequestParam Map<String, String> params,
                               RedirectAttributes ra) {
        if (!paymentService.verifyReturn(params)) {
            ra.addFlashAttribute("error", "Chữ ký thanh toán không hợp lệ");
            return "redirect:/";
        }

        String txnRef = params.get("vnp_TxnRef");
        String transactionId = params.get("vnp_TransactionNo");
        boolean success = paymentService.isPaymentSuccess(params);
        String responseCode = params.get("vnp_ResponseCode");

        try {
            // Gift Card: txnRef dạng "GC<id>"
            if (txnRef != null && txnRef.startsWith("GC")) {
                Long cardId = Long.parseLong(txnRef.substring(2));
                if (success) {
                    GiftCard card = giftCardService.markPaid(cardId, transactionId);
                    ra.addFlashAttribute("success",
                            "Thanh toán thành công! Mã Gift Card của bạn: " + card.getCode());
                } else {
                    giftCardService.deleteIfUnpaid(cardId); // dọn thẻ chưa thanh toán
                    ra.addFlashAttribute("error", "Thanh toán Gift Card thất bại. Mã lỗi: " + responseCode);
                }
                return "redirect:/gift-cards";
            }

            // Đơn hàng thường
            Long orderId = Long.parseLong(txnRef);
            if (success) {
                orderService.confirmPayment(orderId, transactionId);
                return "redirect:/checkout/success?orderId=" + orderId;
            } else {
                orderService.cancelUnpaidOrder(orderId); // hoàn tồn kho/voucher/gift card
                ra.addFlashAttribute("error",
                        "Thanh toán thất bại (mã lỗi: " + responseCode + "). Đơn hàng đã được hủy.");
                return "redirect:/orders/" + orderId;
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi xử lý thanh toán");
            return "redirect:/";
        }
    }

    // ====================== QR (VietQR) - demo ======================

    /** Trang hiển thị mã QR để chuyển khoản. type = ORDER | GIFTCARD. */
    @GetMapping("/qr")
    public String qrPage(@RequestParam String type,
                         @RequestParam Long id,
                         Model model,
                         RedirectAttributes ra) {
        long amount;
        String addInfo;
        String backUrl;

        if ("GIFTCARD".equals(type)) {
            GiftCard card = giftCardService.findById(id).orElse(null);
            if (card == null || card.isPaid()) return "redirect:/gift-cards";
            amount = card.getOriginalValue();
            addInfo = "HANA GC " + id;
            backUrl = "/gift-cards";
        } else {
            Order order = orderService.findById(id).orElse(null);
            if (order == null) return "redirect:/";
            amount = order.getFinalAmount();
            addInfo = "HANA DH " + id;
            backUrl = "/orders/" + id;
        }

        model.addAttribute("type", type);
        model.addAttribute("id", id);
        model.addAttribute("amount", amount);
        model.addAttribute("addInfo", addInfo);
        model.addAttribute("backUrl", backUrl);
        model.addAttribute("qrUrl", paymentService.buildVietQrUrl(amount, addInfo));
        model.addAttribute("accountName", paymentService.getQrAccountName());
        model.addAttribute("accountNo", paymentService.getQrAccountNo());
        return "payment/qr";
    }

    /** Nút "Đã thanh toán" — demo: coi như chuyển khoản thành công. */
    @PostMapping("/qr/confirm")
    public String qrConfirm(@RequestParam String type,
                            @RequestParam Long id,
                            RedirectAttributes ra) {
        try {
            if ("GIFTCARD".equals(type)) {
                GiftCard card = giftCardService.markPaid(id, "QR-" + System.currentTimeMillis());
                ra.addFlashAttribute("success",
                        "Thanh toán thành công! Mã Gift Card của bạn: " + card.getCode());
                return "redirect:/gift-cards";
            } else {
                orderService.confirmPayment(id, "QR-" + System.currentTimeMillis());
                return "redirect:/checkout/success?orderId=" + id;
            }
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Không xác nhận được thanh toán: " + e.getMessage());
            return "redirect:/";
        }
    }

    /** Nút "Hủy" ở trang QR — dọn đơn/thẻ chưa thanh toán. */
    @PostMapping("/qr/cancel")
    public String qrCancel(@RequestParam String type,
                           @RequestParam Long id,
                           RedirectAttributes ra) {
        if ("GIFTCARD".equals(type)) {
            giftCardService.deleteIfUnpaid(id);
            ra.addFlashAttribute("error", "Đã hủy mua Gift Card.");
            return "redirect:/gift-cards";
        } else {
            orderService.cancelUnpaidOrder(id);
            ra.addFlashAttribute("error", "Đã hủy thanh toán. Đơn hàng đã được hủy.");
            return "redirect:/orders/" + id;
        }
    }
}
