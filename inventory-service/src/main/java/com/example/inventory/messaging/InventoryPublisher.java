package com.example.inventory.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventoryPublisher {
 private final RabbitTemplate rabbit;
  
 public InventoryPublisher(RabbitTemplate rabbit){this.rabbit=rabbit;}

 
 public void reserved(Long orderId,Long customerId,List<InventoryLine> lines){
  rabbit.convertAndSend(Messaging.INVENTORY_EXCHANGE,Messaging.INVENTORY_RESERVED,new InventoryReservedEvent(orderId,customerId,lines));
 }
  
 public void failed(Long orderId,Long customerId,String reason){
  rabbit.convertAndSend(Messaging.INVENTORY_EXCHANGE,Messaging.INVENTORY_FAILED,new InventoryReservationFailedEvent(orderId,customerId,reason));
 }
 public record InventoryLine(Long productId,int quantity){}
 public record InventoryReservedEvent(Long orderId,Long customerId,List<InventoryLine> items){}
 public record InventoryReservationFailedEvent(Long orderId,Long customerId,String reason){}
}
