package com.example.cart.dto.response;

import java.math.BigDecimal;

/*
 * Mirrors the product data used by Order Service:
 * id, price and availableQuantity, plus descriptive fields.
 */
public record ProductResponse(
    Long id,
    String sku,
    String name,
    String description,
    BigDecimal price,
    int availableQuantity
) {}
