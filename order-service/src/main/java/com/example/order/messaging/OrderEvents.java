package com.example.order.messaging;

import java.math.BigDecimal;
import java.util.List;

public final class OrderEvents {

    private OrderEvents() {}

    // Published by Order Service when an order is created
    public record OrderCreatedEvent(
            Long orderId,
            Long customerId,
            List<OrderItemEvent> items
    ) {}

    // Individual product line inside an order
    public record OrderItemEvent(
            Long productId,
            Integer quantity
    ) {}

    // Received from Inventory Service
    public record InventoryReservedEvent(
            Long orderId,
            Long customerId,
            List<InventoryLine> items
    ) {}

    public record InventoryLine(
            Long productId,
            Integer quantity
    ) {}

    public record InventoryReservationFailedEvent(
            Long orderId,
            Long customerId,
            String reason
    ) {}

    // Received from Payment Service
    public record PaymentSuccessfulEvent(
            Long orderId,
            Long paymentId
    ) {}

    public record PaymentFailedEvent(
            Long orderId,
            Long customerId,
            String reason
    ) {}

    // Published by Order Service to request payment
    public record OrderPaymentRequest(
            Long orderId,
            Long customerId,
            BigDecimal totalAmount
    ) {}
    public record OrderFailedEvent(
            Long orderId,
            Long customerId,
            String reason
    ) {}
  public record OrderConfirmedEvent(
    Long orderId,
    Long customerId
) {}
}