package com.example.payment.messaging;

import com.example.payment.dto.OrderPaymentRequest;
import com.example.payment.service.PaymentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class OrderEventListener {
    private final PaymentService service;
    private final PaymentEventPublisher publisher;

    public OrderEventListener(PaymentService service, PaymentEventPublisher publisher) {
        this.service = service;
        this.publisher = publisher;
    }

    @RabbitListener(queues = Messaging.ORDER_REQUESTED_QUEUE)
    public void onPaymentRequested(OrderPaymentRequest event) {
        try {
            service.createPending(
                event.orderId(), event.customerId(), event.totalAmount()
            );
            // Do not publish success here. The payment is only PENDING.
        } catch (ResponseStatusException ex) {
            if (ex.getStatusCode().is4xxClientError()) {
                publisher.failed(event.orderId(), event.customerId(), ex.getReason());
                return;
            }
            throw ex; // Infrastructure/server failures should be retried or dead-lettered.
        }
    }
}
