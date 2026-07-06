package com.hana.giftshop.config;

import com.hana.giftshop.model.*;
import com.hana.giftshop.model.enums.UserRole;
import com.hana.giftshop.repository.*;
import com.hana.giftshop.service.VoucherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PromotionBannerRepository bannerRepository;
    private final VoucherRepository voucherRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0) return; // already seeded

        log.info("🌸 Seeding Hana Gift Shop data...");

        // ===== Admin user =====
        User admin = User.builder()
                .email("admin@hanagifte.vn")
                .password(passwordEncoder.encode("admin123"))
                .fullName("Admin Hana")
                .role(UserRole.ADMIN)
                .build();
        userRepository.save(admin);

        // ===== Demo customer =====
        User customer = User.builder()
                .email("khach@gmail.com")
                .password(passwordEncoder.encode("123456"))
                .fullName("Nguyễn Thị Lan")
                .phone("0912345678")
                .birthDate(LocalDate.now().plusDays(2)) // birthday in 2 days → triggers voucher
                .role(UserRole.USER)
                .build();
        userRepository.save(customer);

        // ===== 8 Categories =====
        List<Category> categories = categoryRepository.saveAll(List.of(
            Category.builder().name("Hộp quà theo chủ đề").slug("hop-qua-chu-de")
                .description("Sinh nhật, Tết, Giáng sinh, kỷ niệm").displayOrder(1).build(),
            Category.builder().name("Đồ thủ công mỹ nghệ").slug("do-thu-cong")
                .description("Nến thơm, xà phòng, gốm thủ công").displayOrder(2).build(),
            Category.builder().name("Sản phẩm in ấn cá nhân hóa").slug("in-an-ca-nhan-hoa")
                .description("Cốc, gối, lịch, áo in theo yêu cầu").displayOrder(3).build(),
            Category.builder().name("Phụ kiện & Đồ trang trí").slug("phu-kien-trang-tri")
                .description("Khung ảnh, đèn LED, móc khóa").displayOrder(4).build(),
            Category.builder().name("Chăm sóc cá nhân").slug("cham-soc-ca-nhan")
                .description("Set dưỡng da, tinh dầu, mặt nạ").displayOrder(5).build(),
            Category.builder().name("Thiệp & Văn phòng phẩm").slug("thiep-van-phong-pham")
                .description("Thiệp popup 3D, sổ tay, bút ký tên").displayOrder(6).build(),
            Category.builder().name("Quà tặng công sở").slug("qua-tang-cong-so")
                .description("Quà tặng sếp, đồng nghiệp, đối tác").displayOrder(7).build(),
            Category.builder().name("Quà tặng thú cưng").slug("qua-tang-thu-cuong")
                .description("Đồ chơi, phụ kiện khắc tên cho thú cưng").displayOrder(8).build()
        ));

        Category hopQua = categories.get(0);
        Category thuCong = categories.get(1);
        Category inAn = categories.get(2);
        Category phuKien = categories.get(3);
        Category chamSoc = categories.get(4);
        Category thiep = categories.get(5);
        Category congSo = categories.get(6);
        Category thuCuong = categories.get(7);

        // ===== Products =====
        productRepository.saveAll(List.of(
            // Hộp quà
            Product.builder().category(hopQua).name("Hộp quà sinh nhật Classic")
                .slug("hop-qua-sinh-nhat-classic").price(250000).minPrice(150000).maxPrice(500000)
                .description("Hộp quà sinh nhật được thiết kế sẵn, tùy chỉnh nội dung theo ngân sách. Bao gồm thiệp viết tay và ribbon trang trí.")
                .allowPersonalization(true).personalizationFee(30000).personalizationNote("Nhập tên người nhận và lời chúc")
                .imageUrl("https://images.unsplash.com/photo-1513201099705-a9746e1e201f?w=400").stock(50).build(),
            Product.builder().category(hopQua).name("Hộp quà Tết Premium")
                .slug("hop-qua-tet-premium").price(450000).minPrice(200000).maxPrice(800000)
                .description("Hộp quà Tết cao cấp với thiết kế đỏ vàng truyền thống. Phù hợp biếu tặng dịp Tết Nguyên Đán.")
                .allowPersonalization(true).personalizationFee(30000).personalizationNote("Nhập tên người nhận và lời chúc Tết")
                .imageUrl("https://images.unsplash.com/photo-1607344645866-009c320b63e0?w=400").stock(30).build(),
            Product.builder().category(hopQua).name("Hộp quà kỷ niệm cặp đôi")
                .slug("hop-qua-ky-niem-cap-doi").price(380000).minPrice(250000).maxPrice(600000)
                .description("Hộp quà lãng mạn dành cho các cặp đôi kỷ niệm ngày yêu, ngày cưới. Thiết kế riêng theo yêu cầu.")
                .allowPersonalization(true).personalizationFee(50000).personalizationNote("Nhập tên 2 người và ngày kỷ niệm")
                .imageUrl("https://images.unsplash.com/photo-1549465220-1a8b9238cd48?w=400").stock(40).build(),
            Product.builder().category(hopQua).name("Hộp quà tốt nghiệp")
                .slug("hop-qua-tot-nghiep").price(320000).minPrice(200000).maxPrice(450000)
                .description("Hộp quà mừng tốt nghiệp, thăng chức. Trang trí theo màu sắc trường học.")
                .allowPersonalization(true).personalizationFee(30000)
                .imageUrl("https://images.unsplash.com/photo-1627556592933-e5ef7cf0e7e4?w=400").stock(35).build(),

            // Thủ công
            Product.builder().category(thuCong).name("Nến thơm handmade Lavender")
                .slug("nen-thom-handmade-lavender").price(120000).minPrice(80000).maxPrice(200000)
                .description("Nến thơm handmade từ sáp đậu nành tự nhiên, hương lavender thư giãn. Cháy sạch, thơm lâu 40–50 giờ.")
                .allowPersonalization(false).imageUrl("https://images.unsplash.com/photo-1608181831718-2e39c8027e24?w=400").stock(80).build(),
            Product.builder().category(thuCong).name("Xà phòng thảo mộc thủ công")
                .slug("xa-phong-thao-moc-thu-cong").price(80000).minPrice(50000).maxPrice(120000)
                .description("Xà phòng thủ công từ nguyên liệu tự nhiên: mật ong, yến mạch, tinh dầu. Phù hợp da nhạy cảm.")
                .allowPersonalization(false).imageUrl("https://images.unsplash.com/photo-1600857062241-98e5dba7f025?w=400").stock(100).build(),
            Product.builder().category(thuCong).name("Cốc gốm thủ công mini")
                .slug("coc-gom-thu-cong-mini").price(150000).minPrice(90000).maxPrice(280000)
                .description("Cốc gốm thủ công, mỗi chiếc là một tác phẩm độc bản. Phù hợp uống trà, cà phê.")
                .allowPersonalization(true).personalizationFee(40000).personalizationNote("Khắc tên hoặc thông điệp lên thân cốc")
                .imageUrl("https://images.unsplash.com/photo-1514228742587-6b1558fcca3d?w=400").stock(25).build(),

            // In ấn cá nhân hóa
            Product.builder().category(inAn).name("Cốc in ảnh cá nhân")
                .slug("coc-in-anh-ca-nhan").price(95000).minPrice(80000).maxPrice(150000)
                .description("Cốc sứ cao cấp in ảnh hoặc tên theo yêu cầu. Màu in bền, rõ nét. Dùng được trong lò vi sóng.")
                .allowPersonalization(true).personalizationFee(20000).personalizationNote("Tải ảnh hoặc nhập tên/thông điệp muốn in")
                .imageUrl("https://images.unsplash.com/photo-1585386959984-a4155224a1ad?w=400").stock(200).build(),
            Product.builder().category(inAn).name("Gối ôm in ảnh")
                .slug("goi-om-in-anh").price(150000).minPrice(120000).maxPrice(200000)
                .description("Gối ôm 40×40cm in ảnh hoặc thiết kế theo yêu cầu. Chất liệu vải mềm mịn, in sắc nét.")
                .allowPersonalization(true).personalizationFee(30000).personalizationNote("Tải ảnh muốn in lên gối")
                .imageUrl("https://images.unsplash.com/photo-1584346133934-a3afd9a60a18?w=400").stock(60).build(),
            Product.builder().category(inAn).name("Lịch để bàn cá nhân hóa")
                .slug("lich-de-ban-ca-nhan-hoa").price(130000).minPrice(100000).maxPrice(180000)
                .description("Lịch để bàn 12 tháng với 12 ảnh riêng của bạn. In sắc nét, bìa cứng, đế chắc.")
                .allowPersonalization(true).personalizationFee(50000).personalizationNote("Tải 12 ảnh (1 ảnh/tháng) và nhập tên người nhận")
                .imageUrl("https://images.unsplash.com/photo-1506784365847-bbad939e9335?w=400").stock(40).build(),
            Product.builder().category(inAn).name("Áo thun in theo yêu cầu")
                .slug("ao-thun-in-theo-yeu-cau").price(160000).minPrice(90000).maxPrice(220000)
                .description("Áo thun cotton 100% in thiết kế hoặc ảnh theo yêu cầu. Có đầy đủ size S/M/L/XL.")
                .allowPersonalization(true).personalizationFee(40000).personalizationNote("Tải ảnh/thiết kế và chọn màu áo, size")
                .imageUrl("https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400").stock(80).build(),

            // Phụ kiện
            Product.builder().category(phuKien).name("Khung ảnh gỗ Polaroid")
                .slug("khung-anh-go-polaroid").price(85000).minPrice(60000).maxPrice(180000)
                .description("Khung ảnh gỗ phong cách Polaroid, kèm 5 kẹp gỗ mini. Thích hợp trang trí góc làm việc, phòng ngủ.")
                .allowPersonalization(true).personalizationFee(20000).personalizationNote("Khắc tên hoặc ngày tháng lên khung")
                .imageUrl("https://images.unsplash.com/photo-1560343776-97e7d202ff0e?w=400").stock(60).build(),
            Product.builder().category(phuKien).name("Đèn LED trang trí mini")
                .slug("den-led-trang-tri-mini").price(110000).minPrice(80000).maxPrice(250000)
                .description("Đèn LED dây fairy lights 3 mét, pin USB. Tạo không gian ấm cúng, lung linh cho phòng ngủ.")
                .allowPersonalization(false).imageUrl("https://images.unsplash.com/photo-1483985988355-763728e1935b?w=400").stock(70).build(),

            // Chăm sóc cá nhân
            Product.builder().category(chamSoc).name("Set dưỡng da thiên nhiên")
                .slug("set-duong-da-thien-nhien").price(220000).minPrice(120000).maxPrice(300000)
                .description("Set gồm lotion dưỡng ẩm, body scrub muối biển và tinh dầu thơm. Từ nguyên liệu thiên nhiên, không hóa chất.")
                .allowPersonalization(false).imageUrl("https://images.unsplash.com/photo-1556228578-8c89e6adf883?w=400").stock(45).build(),
            Product.builder().category(chamSoc).name("Tinh dầu thơm & đá khuếch tán")
                .slug("tinh-dau-thom-da-khuech-tan").price(165000).minPrice(100000).maxPrice(250000)
                .description("Bộ tinh dầu thiên nhiên (5ml) kèm đá lava khuếch tán. Hương sả, bạc hà, hoa nhài.")
                .allowPersonalization(false).imageUrl("https://images.unsplash.com/photo-1571781565036-d3f759be73e4?w=400").stock(55).build(),

            // Thiệp
            Product.builder().category(thiep).name("Thiệp popup 3D sinh nhật")
                .slug("thiep-popup-3d-sinh-nhat").price(65000).minPrice(40000).maxPrice(100000)
                .description("Thiệp popup 3D tự thiết kế, bung ra hình bánh kem khi mở. In lời chúc theo yêu cầu.")
                .allowPersonalization(true).personalizationFee(15000).personalizationNote("Nhập lời chúc (tối đa 100 ký tự)")
                .imageUrl("https://images.unsplash.com/photo-1607344645866-009c320b63e0?w=400").stock(120).build(),
            Product.builder().category(thiep).name("Sổ tay da khắc tên")
                .slug("so-tay-da-khac-ten").price(145000).minPrice(80000).maxPrice(200000)
                .description("Sổ tay bìa da PU cao cấp, khắc tên hoặc initials lên bìa. Ruột 192 trang, giấy kem dày.")
                .allowPersonalization(true).personalizationFee(25000).personalizationNote("Nhập tên hoặc initials để khắc lên bìa")
                .imageUrl("https://images.unsplash.com/photo-1517842645767-c639042777db?w=400").stock(35).build(),

            // Quà công sở
            Product.builder().category(congSo).name("Set quà tặng sếp/đối tác")
                .slug("set-qua-tang-sep-doi-tac").price(480000).minPrice(250000).maxPrice(700000)
                .description("Set gồm trà oolong cao cấp, cốc sứ khắc tên và thiệp sang trọng. Hộp đóng gói premium.")
                .allowPersonalization(true).personalizationFee(50000).personalizationNote("Nhập tên người nhận để khắc lên cốc và thiệp")
                .imageUrl("https://images.unsplash.com/photo-1549465220-1a8b9238cd48?w=400").stock(20).build(),
            Product.builder().category(congSo).name("Bộ văn phòng phẩm khắc tên")
                .slug("bo-van-phong-pham-khac-ten").price(250000).minPrice(150000).maxPrice(350000)
                .description("Bộ gồm bút ký, hộp đựng bút, ghi chú gỗ — tất cả khắc tên theo yêu cầu.")
                .allowPersonalization(true).personalizationFee(40000).personalizationNote("Nhập tên hoặc chức danh để khắc")
                .imageUrl("https://images.unsplash.com/photo-1544816155-12df9643f363?w=400").stock(30).build(),

            // Thú cưng
            Product.builder().category(thuCuong).name("Khay ăn uống khắc tên thú cưng")
                .slug("khay-an-uong-khac-ten-thu-cuong").price(120000).minPrice(80000).maxPrice(180000)
                .description("Khay gỗ đựng bát ăn cho chó mèo, khắc tên thú cưng. Chất liệu gỗ thông tự nhiên, an toàn.")
                .allowPersonalization(true).personalizationFee(20000).personalizationNote("Nhập tên thú cưng để khắc")
                .imageUrl("https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=400").stock(40).build(),
            Product.builder().category(thuCuong).name("Đồ chơi handmade cho thú cưng")
                .slug("do-choi-handmade-cho-thu-cuong").price(90000).minPrice(50000).maxPrice(150000)
                .description("Đồ chơi handmade từ vải organic cho chó mèo. An toàn, không độc hại, có nhân catnip cho mèo.")
                .allowPersonalization(false).imageUrl("https://images.unsplash.com/photo-1601758228041-f3b2795255f1?w=400").stock(60).build()
        ));

        // ===== Promotion Banners =====
        bannerRepository.saveAll(List.of(
            PromotionBanner.builder().title("Sale Valentine 20%")
                .subtitle("Ưu đãi đặc biệt ngày 14/2 — Tặng quà cho người thương")
                .discountPercent(20).voucherCode("VALENTINE20")
                .startDate(LocalDate.of(2026, 2, 10)).endDate(LocalDate.of(2026, 2, 16))
                .active(true).displayOrder(1).build(),
            PromotionBanner.builder().title("Quà Tặng Ngày 8/3")
                .subtitle("Giảm 15% + miễn phí gói quà cho tất cả đơn hàng")
                .discountPercent(15).voucherCode("PHUNU15")
                .startDate(LocalDate.of(2026, 3, 5)).endDate(LocalDate.of(2026, 3, 10))
                .active(true).displayOrder(2).build(),
            PromotionBanner.builder().title("Giáng Sinh & Năm Mới 🎄")
                .subtitle("Flash sale 25% — Hộp quà phiên bản giới hạn")
                .discountPercent(25).voucherCode("NOEL25")
                .startDate(LocalDate.of(2026, 12, 20)).endDate(LocalDate.of(2026, 12, 31))
                .active(false).displayOrder(3).build()
        ));

        // ===== Demo Voucher =====
        voucherRepository.save(Voucher.builder()
                .code("WELCOME10")
                .discountPercent(10)
                .minOrderAmount(150000)
                .expiryDate(LocalDateTime.now().plusMonths(6))
                .active(true)
                .birthdayVoucher(false)
                .usageLimit(100)
                .usedCount(0)
                .build());

        // ===== Voucher đi kèm banner khuyến mãi (mã trên banner dùng được ở checkout) =====
        voucherRepository.saveAll(List.of(
            Voucher.builder().code("VALENTINE20").discountPercent(20).minOrderAmount(0)
                .expiryDate(LocalDateTime.of(2026, 2, 16, 23, 59, 59))
                .active(true).birthdayVoucher(false).usageLimit(Integer.MAX_VALUE).usedCount(0).build(),
            Voucher.builder().code("PHUNU15").discountPercent(15).minOrderAmount(0)
                .expiryDate(LocalDateTime.of(2026, 3, 10, 23, 59, 59))
                .active(true).birthdayVoucher(false).usageLimit(Integer.MAX_VALUE).usedCount(0).build(),
            Voucher.builder().code("NOEL25").discountPercent(25).minOrderAmount(0)
                .expiryDate(LocalDateTime.of(2026, 12, 31, 23, 59, 59))
                .active(true).birthdayVoucher(false).usageLimit(Integer.MAX_VALUE).usedCount(0).build()
        ));

        log.info("✅ Seeded: {} categories, {} products, 3 banners, 1 voucher",
                categoryRepository.count(), productRepository.count());
        log.info("📧 Admin: admin@hanagifte.vn / admin123");
        log.info("📧 Demo customer: khach@gmail.com / 123456");
    }
}
