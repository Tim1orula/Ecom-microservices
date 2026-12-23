package com.example.payment.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.*;

@Configuration 
public class RabbitConfig {
  
 @Bean public MessageConverter messageConverter(){return new JacksonJsonMessageConverter();}
  
 @Bean public TopicExchange paymentExchange(){return new TopicExchange(Messaging.PAYMENT_EXCHANGE,true,false);}
  
 @Bean public DirectExchange dlx(){return new DirectExchange(Messaging.DLX,true,false);}
  
 @Bean public Queue orderQueue(){return QueueBuilder.durable(Messaging.ORDER_REQUESTED_QUEUE).deadLetterExchange(Messaging.DLX).deadLetterRoutingKey(Messaging.ORDER_REQUESTED_QUEUE).build();}
  
 @Bean public Queue dlq(){return QueueBuilder.durable(Messaging.ORDER_REQUESTED_DLQ).build();}
  
 @Bean public Binding orderBinding(){return BindingBuilder.bind(orderQueue()).to(paymentExchange()).with(Messaging.PAYMENT_REQUESTED);}
  
 @Bean public Binding dlqBinding(){return BindingBuilder.bind(dlq()).to(dlx()).with(Messaging.ORDER_REQUESTED_QUEUE);}
}
