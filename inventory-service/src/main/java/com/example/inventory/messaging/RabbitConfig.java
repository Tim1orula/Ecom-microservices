package com.example.inventory.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.*;

@Configuration
public class RabbitConfig {
  
 @Bean 
 public MessageConverter messageConverter(){
   return new JacksonJsonMessageConverter();
 }
 @Bean 
 public TopicExchange orderExchange(){
   return new TopicExchange(Messaging.ORDER_EXCHANGE,true,false);
 }
 @Bean public TopicExchange inventoryExchange(){
   return new TopicExchange(Messaging.INVENTORY_EXCHANGE,true,false);
 }
 @Bean public TopicExchange paymentExchange(){
   return new TopicExchange(Messaging.PAYMENT_EXCHANGE,true,false);
 }
 @Bean public DirectExchange dlx(){
   return new DirectExchange(Messaging.DLX,true,false);
 }
 @Bean public Queue orderCreatedQueue(){
   return QueueBuilder.durable(Messaging.ORDER_CREATED_QUEUE).deadLetterExchange(Messaging.DLX).deadLetterRoutingKey(Messaging.ORDER_CREATED_QUEUE).build();
 }
 @Bean public Queue paymentFailedQueue(){
   return QueueBuilder.durable(Messaging.PAYMENT_FAILED_QUEUE).build();
 }
 @Bean public Queue orderCreatedDlq(){
   return QueueBuilder.durable(Messaging.ORDER_CREATED_DLQ).build();
 }
 @Bean public Binding orderCreatedBinding(){
   return BindingBuilder.bind(orderCreatedQueue()).to(orderExchange()).with(Messaging.ORDER_CREATED);
 }
 @Bean public Binding paymentFailedBinding(){
   return BindingBuilder.bind(paymentFailedQueue()).to(paymentExchange()).with(Messaging.PAYMENT_FAILED);
 }
 @Bean public Binding dlqBinding(){
   return BindingBuilder.bind(orderCreatedDlq()).to(dlx()).with(Messaging.ORDER_CREATED_QUEUE);
 }
}
