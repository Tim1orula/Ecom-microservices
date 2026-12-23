package com.example.payment.messaging;
import java.math.BigDecimal;
public record OrderPaymentRequest(Long orderId,Long customerId,BigDecimal totalAmount){}
