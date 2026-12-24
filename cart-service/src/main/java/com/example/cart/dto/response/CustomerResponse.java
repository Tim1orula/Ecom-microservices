package com.example.cart.dto.response;

/*
 * Mirrors the Customer Service response fields used by the other services.
 * The cart only needs id and active to validate a customer.
 */
public record CustomerResponse(
    Long id,
    String name,
    String email,
    boolean active
) {}
