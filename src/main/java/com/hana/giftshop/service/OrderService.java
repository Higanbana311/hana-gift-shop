package com.hana.giftshop.service;

import com.hana.giftshop.model.*;
import com.hana.giftshop.model.enums.*;
import com.hana.giftshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final VoucherService voucherService;
    private final GiftCardService giftCardService;

    @Transactional
    public Order createOrder(User user, String recipientName, String recipientPhone,
                              String shippingAddress, PaymentMethod paymentMethod,
                              String voucherCode, String giftCardCode, String note) {

        Cart cart = cartService.getOrCreateCart(user);
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Giỏ hàng trống");
        }

        // Kiểm tra tồn kho: gộp số lượng theo từng sản phẩm
        Map<Long, Integer> requestedQty = new LinkedHashMap<>();
        for (CartItem ci : cart.getItems()) {
            requestedQty.merge(ci.getProduct().getId(), ci.getQuantity(), Integer::sum);
        }
        for (Map.Entry<Long, Integer> e : requestedQty.entrySet()) {
            Product p = productRepository.findById(e.getKey())
                    .orElseThrow(() -> new IllegalStateException("Sản phẩm không tồn tại"));
            if (p.getStock() < e.getValue()) {
                throw new IllegalStateException(
                        "Sản phẩm \"" + p.getName() + "\" không đủ hàng (còn " + p.getStock() + ").");
            }
        }

        long totalAmount = cart.getTotalAmount();
        long discountAmount = 0;
        String appliedVoucher = null;
        String appliedGiftCard = null;

        // Apply VIP discount (10%)
        if (user.isVip()) {
            discountAmount += totalAmount * 10 / 100;
        }

        // Apply voucher
        Voucher voucher = null;
        if (voucherCode != null && !voucherCode.isBlank()) {
            Optional<Voucher> v = voucherService.findByCode(voucherCode);
            if (v.isPresent() && v.get().isValid()
                    && totalAmount >= v.get().getMinOrderAmount()
                    && isVoucherOwnedBy(v.get(), user)) {
                voucher = v.get();
                long vDiscount = voucherService.calculateDiscount(voucher, totalAmount);
                discountAmount = Math.max(discountAmount, vDiscount); // take best discount
                appliedVoucher = voucher.getCode();
            }
        }

        long afterDiscount = totalAmount - discountAmount;

        // Apply gift card
        GiftCard giftCard = null;
        long giftCardUsed = 0;
        if (giftCardCode != null && !giftCardCode.isBlank()) {
            Optional<GiftCard> gc = giftCardService.findByCode(giftCardCode);
            if (gc.isPresent() && gc.get().canUse()) {
                giftCard = gc.get();
                giftCardUsed = giftCardService.applyToOrder(giftCard, afterDiscount);
                appliedGiftCard = giftCard.getCode();
            }
        }

        long finalAmount = Math.max(0, afterDiscount - giftCardUsed);

        Order order = Order.builder()
                .user(user)
                .paymentMethod(paymentMethod)
                .totalAmount(totalAmount)
                .discountAmount(discountAmount + giftCardUsed)
                .finalAmount(finalAmount)
                .voucherCode(appliedVoucher)
                .giftCardCode(appliedGiftCard)
                .giftCardAmount(giftCardUsed)
                .recipientName(recipientName)
                .recipientPhone(recipientPhone)
                .shippingAddress(shippingAddress)
                .note(note)
                .build();

        // Convert cart items to order items
        for (CartItem ci : cart.getItems()) {
            OrderItem oi = OrderItem.builder()
                    .order(order)
                    .product(ci.getProduct())
                    .quantity(ci.getQuantity())
                    .unitPrice(ci.getProduct().getPrice())
                    .personalizationFee(ci.isPersonalized() ? ci.getProduct().getPersonalizationFee() : 0)
                    .wrapOption(ci.getWrapOption())
                    .personalizationText(ci.getPersonalizationText())
                    .personalizationImagePath(ci.getPersonalizationImagePath())
                    .build();
            order.getItems().add(oi);
        }

        Order saved = orderRepository.save(order);

        // Trừ tồn kho
        for (Map.Entry<Long, Integer> e : requestedQty.entrySet()) {
            productRepository.findById(e.getKey()).ifPresent(p -> {
                p.setStock(p.getStock() - e.getValue());
                productRepository.save(p);
            });
        }

        // Deduct gift card balance
        if (giftCard != null && giftCardUsed > 0) {
            giftCardService.deductBalance(giftCard, giftCardUsed);
        }

        // Mark voucher used
        if (voucher != null) {
            voucherService.markUsed(voucher);
        }

        // Clear cart
        cartService.clearCart(user);

        return saved;
    }

    /** Voucher không gán cho user cụ thể (public) hoặc gán đúng user hiện tại thì mới dùng được. */
    private boolean isVoucherOwnedBy(Voucher voucher, User user) {
        return voucher.getTargetUser() == null
                || voucher.getTargetUser().getId().equals(user.getId());
    }

    @Transactional
    public void confirmPayment(Long orderId, String txnId) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setPaymentStatus(PaymentStatus.PAID);
            order.setStatus(OrderStatus.PROCESSING);
            order.setVnpayTransactionId(txnId);
            orderRepository.save(order);
        });
    }

    @Transactional
    public void confirmCODOrder(Long orderId) {
        orderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);
        });
    }

    @Transactional
    public void updateStatus(Long orderId, OrderStatus status) {
        orderRepository.findById(orderId).ifPresent(order -> {
            // Hủy đơn phải đi qua luồng hoàn trả (tồn kho, voucher, gift card)
            if (status == OrderStatus.CANCELLED) {
                doCancel(order);
                return;
            }
            OrderStatus old = order.getStatus();
            order.setStatus(status);
            orderRepository.save(order);
            // Chỉ tính "đơn hoàn thành" để lên VIP khi đơn thực sự được giao
            if (status == OrderStatus.DELIVERED && old != OrderStatus.DELIVERED) {
                incrementUserOrderCount(order.getUser());
            }
        });
    }

    /** Khách hủy đơn của chính mình (chỉ khi chưa giao). */
    @Transactional
    public void cancelOrder(Long orderId, User user) {
        Order order = orderRepository.findById(orderId)
                .filter(o -> o.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đơn hàng"));
        if (order.getStatus() == OrderStatus.SHIPPED || order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Đơn đang giao hoặc đã giao, không thể hủy. Vui lòng liên hệ shop.");
        }
        doCancel(order);
    }

    /**
     * Hủy đơn do thanh toán thất bại hoặc khách bỏ ngang (chỉ khi CHƯA thanh toán).
     * Dùng cho nhánh return thất bại của VNPay / nút hủy ở trang QR.
     */
    @Transactional
    public void cancelUnpaidOrder(Long orderId) {
        orderRepository.findById(orderId).ifPresent(order -> {
            if (order.getPaymentStatus() != PaymentStatus.PAID) {
                doCancel(order);
            }
        });
    }

    /** Xử lý hủy: hoàn tồn kho, hoàn lượt voucher, hoàn số dư gift card. */
    private void doCancel(Order order) {
        if (order.getStatus() == OrderStatus.CANCELLED) return;

        // Hoàn tồn kho
        for (OrderItem oi : order.getItems()) {
            productRepository.findById(oi.getProduct().getId()).ifPresent(p -> {
                p.setStock(p.getStock() + oi.getQuantity());
                productRepository.save(p);
            });
        }
        // Hoàn lượt dùng voucher
        voucherService.unmarkUsed(order.getVoucherCode());
        // Hoàn số dư gift card đã trừ
        giftCardService.refundBalance(order.getGiftCardCode(), order.getGiftCardAmount());

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    public Page<Order> getAllOrders(int page) {
        return orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, 20));
    }

    private void incrementUserOrderCount(User user) {
        user.incrementOrderCount();
        userRepository.save(user);
    }
}
