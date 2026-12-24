
package com.example.order.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.*;

@Configuration
public class RabbitConfig {

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(Messaging.ORDER_EXCHANGE, true, false);
    }
    @Bean
    public TopicExchange orderFailedExchange() {
        return new TopicExchange(Messaging.ORDER_FAILED_EXCHANGE, true, false);
    }
    @Bean
    public TopicExchange inventoryExchange() {
        return new TopicExchange(Messaging.INVENTORY_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange(Messaging.PAYMENT_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange dlx() {
        return new DirectExchange(Messaging.DLX, true, false);
    }

    @Bean
    public Queue inventoryReservedQueue() {
        return QueueBuilder.durable(Messaging.INVENTORY_RESERVED_QUEUE)
                .deadLetterExchange(Messaging.DLX)
                .deadLetterRoutingKey(Messaging.INVENTORY_RESERVED_QUEUE)
                .build();
    }

    @Bean
    public Queue inventoryFailedQueue() {
        return QueueBuilder.durable(Messaging.INVENTORY_FAILED_QUEUE).build();
    }

    @Bean
    public Queue paymentSuccessQueue() {
        return QueueBuilder.durable(Messaging.PAYMENT_SUCCESS_QUEUE).build();
    }

    @Bean
    public Queue paymentFailedQueue() {
        return QueueBuilder.durable(Messaging.PAYMENT_FAILED_QUEUE).build();
    }

    @Bean
    public Queue inventoryReservedDlq() {
        return QueueBuilder.durable(Messaging.INVENTORY_RESERVED_DLQ).build();
    }

    @Bean
    public Binding inventoryReservedBinding() {
        return BindingBuilder.bind(inventoryReservedQueue())
                .to(inventoryExchange())
                .with(Messaging.INVENTORY_RESERVED);
    }

    @Bean
    public Binding inventoryFailedBinding() {
        return BindingBuilder.bind(inventoryFailedQueue())
                .to(inventoryExchange())
                .with(Messaging.INVENTORY_FAILED);
    }

    @Bean
    public Binding paymentSuccessBinding() {
        return BindingBuilder.bind(paymentSuccessQueue())
                .to(paymentExchange())
                .with(Messaging.PAYMENT_SUCCESSFUL);
    }

    @Bean
    public Binding paymentFailedBinding() {
        return BindingBuilder.bind(paymentFailedQueue())
                .to(paymentExchange())
                .with(Messaging.PAYMENT_FAILED);
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(inventoryReservedDlq())
                .to(dlx())
                .with(Messaging.INVENTORY_RESERVED_QUEUE);
    }
}
