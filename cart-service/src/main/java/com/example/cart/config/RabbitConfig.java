
package com.example.cart.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.amqp.support.converter.*;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    //exchanges
    public static final String ORDER_EXCHANGE = "order.events";
    public static final String ORDER_FAILED_EXCHANGE = "order.events.failed";

    //Queues cart service listens to
    public static final String ORDER_CONFIRMED_QUEUE = "cart.order-confirmed";
    public static final String ORDER_FAILED_QUEUE = "cart.order-failed";

    //routing keys
    public static final String ORDER_CONFIRMED = "order.confirmed";
    public static final String ORDER_FAILED = "order.failed";

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }
    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(ORDER_EXCHANGE, true, false);
    }

    @Bean
    public TopicExchange orderFailedExchange() {
        return new TopicExchange(ORDER_FAILED_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderConfirmedQueue() {
        return new Queue(ORDER_CONFIRMED_QUEUE, true);
    }

    @Bean
    public Queue orderFailedQueue() {
        return new Queue(ORDER_FAILED_QUEUE, true);
    }

    @Bean
    public Binding orderConfirmedBinding() {
        return BindingBuilder
                .bind(orderConfirmedQueue())
                .to(orderExchange())
                .with(ORDER_CONFIRMED);
    }

    @Bean
    public Binding orderFailedBinding() {
        return BindingBuilder
                .bind(orderFailedQueue())
                .to(orderFailedExchange())
                .with(ORDER_FAILED);
    }
}
