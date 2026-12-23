package com.example.payment.dto;

import java.math.BigDecimal;

public record OrderPaymentRequest(
    Long orderId,
    Long customerId,
    BigDecimal totalAmount
) {}
