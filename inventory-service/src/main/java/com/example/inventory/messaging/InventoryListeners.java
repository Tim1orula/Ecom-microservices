package com.example.inventory.messaging;

import com.example.inventory.dto.OrderCreatedEvent;
import com.example.inventory.dto.PaymentFailedEvent;
import com.example.inventory.service.InventoryService;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryListeners {
 private final InventoryService service;
  
 public InventoryListeners(InventoryService service){
   this.service=service;
 }
 @RabbitListener(queues=Messaging.ORDER_CREATED_QUEUE) 
 public void orderCreated(OrderCreatedEvent event){
   service.reserve(event);
 }
 @RabbitListener(queues=Messaging.PAYMENT_FAILED_QUEUE)
 public void paymentFailed(PaymentFailedEvent event){
   service.release(event.orderId(),event.reason());
 }
}
