package com.example.cart.event;
public record OrderFailedEvent(Long orderId,Long customerId,String reason) {}
