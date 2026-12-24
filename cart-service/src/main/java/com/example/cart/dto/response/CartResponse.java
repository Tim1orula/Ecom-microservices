package com.example.cart.dto.response;

import com.example.cart.entity.CartStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartResponse(
    Long id,
    Long customerId,
    CartStatus status,
    List<CartItemResponse> items,
    Integer totalItems,
    BigDecimal totalAmount,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}
