package com.example.payment.service;

import com.example.payment.dto.CustomerResponse;
import com.example.payment.entity.Payment;
import com.example.payment.entity.PaymentStatus;
import com.example.payment.messaging.PaymentEventPublisher;
import com.example.payment.repository.PaymentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository repo;
    private final RestClient customerClient;
    private final PaymentEventPublisher publisher;

    public PaymentService(
        PaymentRepository repo,
        RestClient customerClient,
        PaymentEventPublisher publisher
    ) {
        this.repo = repo;
        this.customerClient = customerClient;
        this.publisher = publisher;
    }

    // Called when the Order Service publishes OrderPaymentRequest.
    @Transactional
    public Payment createPending(Long orderId, Long customerId, BigDecimal amount) {
        if (orderId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orderId is required");
        }

        var existing = repo.findByOrderId(orderId);
        if (existing.isPresent()) {
            Payment prior = existing.get();
            if (!prior.getCustomerId().equals(customerId)
                || prior.getAmount().compareTo(amount) != 0) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A different payment already exists for this order"
                );
            }
            return prior; // Idempotent handling of a repeated order event.
        }

        validate(customerId, amount);
        verifyCustomer(customerId);
        return repo.save(new Payment(customerId, amount, orderId));
    }

    @Transactional
    public Payment confirmSuccessful(Long paymentId) {
        Payment payment = getForUpdate(paymentId);
        requirePending(payment);

        payment.markSuccessful();
        Payment saved = repo.save(payment);
        afterCommit(() -> publisher.successful(saved.getOrderId(), saved.getId()));
        return saved;
    }

    @Transactional
    public Payment confirmFailed(Long paymentId, String reason) {
        Payment payment = getForUpdate(paymentId);
        requirePending(payment);

        if (reason == null || reason.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "A failure reason is required"
            );
        }

        payment.markFailed(reason);
        Payment saved = repo.save(payment);
        afterCommit(() -> publisher.failed(
            saved.getOrderId(), saved.getCustomerId(), saved.getFailureReason()
        ));
        return saved;
    }

    @Transactional(readOnly = true)
    public Payment get(Long id) {
        return repo.findById(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment " + id + " not found")
        );
    }

    @Transactional(readOnly = true)
    public List<Payment> all() {
        return repo.findAll();
    }

    private Payment getForUpdate(Long id) {
        return repo.findByIdForUpdate(id).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment " + id + " not found")
        );
    }

    private void requirePending(Payment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Only PENDING payments can be confirmed"
            );
        }
    }

    private void validate(Long customerId, BigDecimal amount) {
        if (customerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "customerId is required");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than zero");
        }
    }

    private void verifyCustomer(Long id) {
        try {
            CustomerResponse customer = customerClient.get()
                .uri("/api/customers/{id}", id)
                .retrieve()
                .body(CustomerResponse.class);

            if (customer == null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY, "Invalid Customer Service response"
                );
            }
            if (!customer.active()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer is inactive");
            }
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer " + id + " not found");
        } catch (RestClientException ex) {
            throw new ResponseStatusException(
                HttpStatus.BAD_GATEWAY, "Unable to verify customer with Customer Service"
            );
        }
    }

    private void afterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        action.run();
                    }
                }
            );
        } else {
            action.run();
        }
    }
}
