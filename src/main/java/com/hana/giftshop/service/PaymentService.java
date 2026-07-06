package com.hana.giftshop.service;

import com.hana.giftshop.model.GiftCard;
import com.hana.giftshop.model.Order;
import com.hana.giftshop.util.VNPayUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

@Service
@RequiredArgsConstructor
public class PaymentService {

    @Value("${vnpay.tmn-code}")
    private String tmnCode;

    @Value("${vnpay.hash-secret}")
    private String hashSecret;

    @Value("${vnpay.payment-url}")
    private String paymentUrl;

    @Value("${vnpay.return-url}")
    private String returnUrl;

    @Value("${qr.bank-bin}")
    private String qrBankBin;

    @Value("${qr.account-no}")
    private String qrAccountNo;

    @Value("${qr.account-name}")
    private String qrAccountName;

    public String createVNPayUrl(Order order, HttpServletRequest request) {
        return buildUrl(String.valueOf(order.getId()),
                order.getFinalAmount(),
                "Thanh toan don hang #" + order.getId(),
                request);
    }

    /** URL thanh toán khi mua Gift Card. txnRef tiền tố "GC" để phân biệt với đơn hàng. */
    public String createGiftCardVNPayUrl(GiftCard card, HttpServletRequest request) {
        return buildUrl("GC" + card.getId(),
                card.getOriginalValue(),
                "Mua Gift Card #" + card.getId(),
                request);
    }

    private String buildUrl(String txnRef, long amountVnd, String orderInfo, HttpServletRequest request) {
        long amount = amountVnd * 100; // VNPay expects amount * 100
        String createDate = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());

        Map<String, String> params = new TreeMap<>();
        params.put("vnp_Version", "2.1.0");
        params.put("vnp_Command", "pay");
        params.put("vnp_TmnCode", tmnCode);
        params.put("vnp_Amount", String.valueOf(amount));
        params.put("vnp_CurrCode", "VND");
        params.put("vnp_TxnRef", txnRef);
        params.put("vnp_OrderInfo", orderInfo);
        params.put("vnp_OrderType", "other");
        params.put("vnp_Locale", "vn");
        params.put("vnp_ReturnUrl", returnUrl);
        params.put("vnp_IpAddr", getIpAddress(request));
        params.put("vnp_CreateDate", createDate);

        return VNPayUtil.buildPaymentUrl(tmnCode, hashSecret, paymentUrl, params);
    }

    /** Sinh URL ảnh QR động (VietQR) kèm số tiền và nội dung chuyển khoản. */
    public String buildVietQrUrl(long amount, String addInfo) {
        String info = URLEncoder.encode(addInfo, StandardCharsets.UTF_8);
        String name = URLEncoder.encode(qrAccountName, StandardCharsets.UTF_8);
        return "https://img.vietqr.io/image/" + qrBankBin + "-" + qrAccountNo
                + "-compact2.png?amount=" + amount + "&addInfo=" + info + "&accountName=" + name;
    }

    public String getQrAccountName() { return qrAccountName; }

    public String getQrAccountNo() { return qrAccountNo; }

    public boolean verifyReturn(Map<String, String> params) {
        return VNPayUtil.verifySignature(params, hashSecret);
    }

    public boolean isPaymentSuccess(Map<String, String> params) {
        return "00".equals(params.get("vnp_ResponseCode")) &&
               "00".equals(params.get("vnp_TransactionStatus"));
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
        return ip;
    }
}
