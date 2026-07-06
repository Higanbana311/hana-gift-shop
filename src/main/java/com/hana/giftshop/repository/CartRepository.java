package com.hana.giftshop.repository;

import com.hana.giftshop.model.Cart;
import com.hana.giftshop.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUser(User user);
}
