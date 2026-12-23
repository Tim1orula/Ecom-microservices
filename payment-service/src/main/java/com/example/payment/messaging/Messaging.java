package com.example.payment.messaging;

public final class Messaging {
  
 private Messaging(){}
  
 public static final String PAYMENT_EXCHANGE="payment.events";
  
 public static final String PAYMENT_REQUESTED="payment.requested", PAYMENT_SUCCESSFUL="payment.successful", PAYMENT_FAILED="payment.failed";
  
 public static final String ORDER_REQUESTED_QUEUE="payment.order-requested", DLX="payment.dlx", ORDER_REQUESTED_DLQ="payment.order-requested.dlq";
}
