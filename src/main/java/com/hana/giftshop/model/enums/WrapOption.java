package com.hana.giftshop.model.enums;

public enum WrapOption {
    NONE("Không gói quà", 0),
    STANDARD("Gói tiêu chuẩn", 15000),
    PREMIUM("Gói cao cấp", 35000);

    private final String displayName;
    private final long price;

    WrapOption(String displayName, long price) {
        this.displayName = displayName;
        this.price = price;
    }

    public String getDisplayName() { return displayName; }
    public long getPrice() { return price; }
}
