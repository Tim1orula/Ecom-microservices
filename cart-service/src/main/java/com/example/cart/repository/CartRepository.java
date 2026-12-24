
package com.example.cart.repository;

import com.example.cart.entity.Cart;
import com.example.cart.entity.CartStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCustomerIdAndStatus(
        Long customerId,
        CartStatus status
    );

    Optional<Cart> findByOrderId(Long orderId);

    Optional<Cart> findFirstByCustomerIdOrderByCreatedAtDesc(
        Long customerId
    );
}
