package com.hana.giftshop.model.enums;

public enum PaymentMethod {
    VNPAY("VNPay"),
    QR("Chuyển khoản QR (VietQR)"),
    COD("Thanh toán khi nhận hàng");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
