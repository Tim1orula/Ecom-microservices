package com.example.inventory.messaging;

public final class Messaging {
  
 private Messaging(){}

 //exchanges 
 public static final String ORDER_EXCHANGE="order.events", INVENTORY_EXCHANGE="inventory.events", PAYMENT_EXCHANGE="payment.events";

 //binding
 public static final String ORDER_CREATED="order.created", INVENTORY_RESERVED="inventory.reserved", INVENTORY_FAILED="inventory.reservation-failed", PAYMENT_FAILED="payment.failed";

 // queues this service listens to
 public static final String ORDER_CREATED_QUEUE="inventory.order-created", PAYMENT_FAILED_QUEUE="inventory.payment-failed";

  //dead letter exchange and queue.
 public static final String DLX="inventory.dlx", ORDER_CREATED_DLQ="inventory.order-created.dlq";
}
