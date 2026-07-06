package com.hana.giftshop.service;

import com.hana.giftshop.model.*;
import com.hana.giftshop.model.enums.WrapOption;
import com.hana.giftshop.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    private static final String UPLOAD_DIR = "uploads/personalization/";

    @Transactional
    public Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> {
            Cart cart = Cart.builder().user(user).build();
            return cartRepository.save(cart);
        });
    }

    @Transactional
    public void addItem(User user, Long productId, int quantity, boolean personalized,
                        String personalizationText, MultipartFile personalizationImage,
                        WrapOption wrapOption) throws IOException {

        Cart cart = getOrCreateCart(user);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Sản phẩm không tồn tại"));

        // Check if same product (without personalization) already in cart
        if (!personalized) {
            cart.getItems().stream()
                    .filter(i -> i.getProduct().getId().equals(productId) && !i.isPersonalized())
                    .findFirst()
                    .ifPresentOrElse(
                            item -> item.setQuantity(item.getQuantity() + quantity),
                            () -> cart.getItems().add(buildCartItem(cart, product, quantity,
                                    false, null, null, wrapOption))
                    );
        } else {
            String imagePath = null;
            if (personalizationImage != null && !personalizationImage.isEmpty()) {
                imagePath = savePersonalizationImage(personalizationImage);
            }
            cart.getItems().add(buildCartItem(cart, product, quantity,
                    true, personalizationText, imagePath, wrapOption));
        }
        cartRepository.save(cart);
    }

    @Transactional
    public void updateQuantity(User user, Long cartItemId, int quantity) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().stream()
                .filter(i -> i.getId().equals(cartItemId))
                .findFirst()
                .ifPresent(item -> {
                    if (quantity <= 0) {
                        cart.getItems().remove(item);
                    } else {
                        item.setQuantity(quantity);
                    }
                });
        cartRepository.save(cart);
    }

    @Transactional
    public void removeItem(User user, Long cartItemId) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().removeIf(i -> i.getId().equals(cartItemId));
        cartRepository.save(cart);
    }

    @Transactional
    public void clearCart(User user) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private CartItem buildCartItem(Cart cart, Product product, int quantity,
                                    boolean personalized, String text, String imagePath,
                                    WrapOption wrapOption) {
        return CartItem.builder()
                .cart(cart)
                .product(product)
                .quantity(quantity)
                .personalized(personalized)
                .personalizationText(text)
                .personalizationImagePath(imagePath)
                .wrapOption(wrapOption != null ? wrapOption : WrapOption.NONE)
                .build();
    }

    private String savePersonalizationImage(MultipartFile file) throws IOException {
        Files.createDirectories(Paths.get(UPLOAD_DIR));
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path path = Paths.get(UPLOAD_DIR + filename);
        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
        return filename;
    }
}
