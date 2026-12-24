package com.example.order.messaging;

import com.example.order.entity.Order;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderEventPublisher {
  
 private final RabbitTemplate rabbit; 
  
 public OrderEventPublisher(RabbitTemplate r){rabbit=r;}

 //publishes an order has been created
 public void orderCreated(Order order){
  var items=order.getItems().stream().map(i->new OrderEvents.OrderItemEvent(i.getProductId(),i.getQuantity())).toList();
  rabbit.convertAndSend(Messaging.ORDER_EXCHANGE,Messaging.ORDER_CREATED,new OrderEvents.OrderCreatedEvent(order.getId(),order.getCustomerId(),items));
 }
 // publishes inventory has reserved order,,now payment should proceed
 public void requestPayment(Order order){rabbit.convertAndSend(Messaging.PAYMENT_EXCHANGE,Messaging.PAYMENT_REQUESTED,new OrderEvents.OrderPaymentRequest(order.getId(),order.getCustomerId(),order.getTotalAmount()));
 }
 public void orderFailed(Order order){
  rabbit.convertAndSend(Messaging.ORDER_FAILED_EXCHANGE,Messaging.ORDER_FAILED,new OrderEvents.OrderFailedEvent(order.getId(),order.getCustomerId(),order.getFailureReason()));
 }
 public void orderConfirmed(Order order) {
    rabbit.convertAndSend(
        Messaging.ORDER_EXCHANGE,
        Messaging.ORDER_CONFIRMED,
        new OrderEvents.OrderConfirmedEvent(
            order.getId(),
            order.getCustomerId()
        )
    );
 }
}
