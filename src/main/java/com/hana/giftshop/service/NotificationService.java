package com.hana.giftshop.service;

import com.hana.giftshop.model.User;
import com.hana.giftshop.model.Voucher;
import com.hana.giftshop.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final UserRepository userRepository;
    private final VoucherService voucherService;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    // Chạy mỗi ngày lúc 8:00 sáng để kiểm tra sinh nhật ngày mai
    @Scheduled(cron = "0 0 8 * * *")
    public void sendBirthdayVouchers() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<User> users = userRepository.findUsersWithBirthdayTomorrow(tomorrow);
        for (User user : users) {
            try {
                Voucher voucher = voucherService.createBirthdayVoucher(user);
                sendBirthdayEmail(user, voucher);
                log.info("Gửi voucher sinh nhật cho: {}", user.getEmail());
            } catch (Exception e) {
                log.error("Lỗi gửi voucher sinh nhật cho {}: {}", user.getEmail(), e.getMessage());
            }
        }
    }

    private void sendBirthdayEmail(User user, Voucher voucher) {
        // Chưa cấu hình SMTP thì bỏ qua gửi mail (voucher vẫn được tạo ở DB).
        if (mailUsername == null || mailUsername.isBlank()) {
            log.info("SMTP chưa cấu hình — bỏ qua gửi email sinh nhật cho {}. Voucher {} đã được tạo.",
                    user.getEmail(), voucher.getCode());
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(user.getEmail());
            message.setSubject("🎂 Hana tặng bạn quà sinh nhật!");
            message.setText(
                "Chào " + user.getFullName() + ",\n\n" +
                "Hana Gift Shop chúc bạn sinh nhật vui vẻ! 🎉\n\n" +
                "Để mừng ngày đặc biệt của bạn, chúng tôi tặng bạn mã giảm giá 10% cho đơn hàng tiếp theo:\n\n" +
                "Mã voucher: " + voucher.getCode() + "\n" +
                "Hiệu lực: 30 ngày\n\n" +
                "Truy cập hanagifte.vn để chọn món quà ý nghĩa nhé!\n\n" +
                "Trân trọng,\nHana Gift Shop"
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.warn("Không thể gửi email sinh nhật (mail server chưa cấu hình): {}", e.getMessage());
        }
    }
}
