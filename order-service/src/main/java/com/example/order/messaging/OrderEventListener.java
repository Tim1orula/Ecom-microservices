package com.example.order.messaging;

import com.example.order.messaging.OrderEvents.*;
import com.example.order.service.OrderService;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class OrderEventListener {
 private final OrderService service;
 
 public OrderEventListener(OrderService s){service=s;}
  
 @RabbitListener(queues=Messaging.INVENTORY_RESERVED_QUEUE) 
 public void inventoryReserved(InventoryReservedEvent e){service.inventoryReserved(e);}
  
 @RabbitListener(queues=Messaging.INVENTORY_FAILED_QUEUE) public void inventoryFailed(InventoryReservationFailedEvent e){service.inventoryFailed(e);}
  
 @RabbitListener(queues=Messaging.PAYMENT_SUCCESS_QUEUE) public void paymentSucceeded(PaymentSuccessfulEvent e){service.paymentSucceeded(e);}
  
 @RabbitListener(queues=Messaging.PAYMENT_FAILED_QUEUE) public void paymentFailed(PaymentFailedEvent e){service.paymentFailed(e);}
}
