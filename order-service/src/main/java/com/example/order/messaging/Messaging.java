package com.example.order.messaging;
public final class Messaging {
  
 private Messaging(){}

  //exchanges
 public static final String ORDER_EXCHANGE="order.events", INVENTORY_EXCHANGE="inventory.events", PAYMENT_EXCHANGE="payment.events",
 ORDER_FAILED_EXCHANGE="order.events.failed";

  //routing keys
 public static final String ORDER_CREATED="order.created", INVENTORY_RESERVED="inventory.reserved", INVENTORY_FAILED="inventory.reservation-failed", PAYMENT_REQUESTED="payment.requested", PAYMENT_SUCCESSFUL="payment.successful", PAYMENT_FAILED="payment.failed",ORDER_FAILED="order.failed",ORDER_CONFIRMED = "order.confirmed";
  //queues where order service receives events
 public static final String INVENTORY_RESERVED_QUEUE="order.inventory-reserved", INVENTORY_FAILED_QUEUE="order.inventory-failed", PAYMENT_SUCCESS_QUEUE="order.payment-success", PAYMENT_FAILED_QUEUE="order.payment-failed";

 //dead letter queue and exchange
 public static final String DLX="order.dlx", INVENTORY_RESERVED_DLQ="order.inventory-reserved.dlq";
}
