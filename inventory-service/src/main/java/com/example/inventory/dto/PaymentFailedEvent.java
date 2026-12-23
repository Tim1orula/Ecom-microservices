package com.example.inventory.dto;
public record PaymentFailedEvent(Long orderId, Long customerId, String reason) {}
