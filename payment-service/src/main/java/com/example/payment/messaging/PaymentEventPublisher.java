package com.example.payment.messaging;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventPublisher {
 private final RabbitTemplate rabbit; 
  
 public PaymentEventPublisher(RabbitTemplate r){rabbit=r;}
  
 public void successful(Long orderId,Long paymentId){rabbit.convertAndSend(Messaging.PAYMENT_EXCHANGE,Messaging.PAYMENT_SUCCESSFUL,new PaymentSuccessfulEvent(orderId,paymentId));}
  
 public void failed(Long orderId,Long customerId,String reason){rabbit.convertAndSend(Messaging.PAYMENT_EXCHANGE,Messaging.PAYMENT_FAILED,new PaymentFailedEvent(orderId,customerId,reason));}
  
 public record PaymentSuccessfulEvent(Long orderId,Long paymentId){}
 public record PaymentFailedEvent(Long orderId,Long customerId,String reason){}
}
