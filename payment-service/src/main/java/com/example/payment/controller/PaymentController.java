package com.example.payment.controller;

import com.example.payment.dto.PaymentFailureRequest;
import com.example.payment.entity.Payment;
import com.example.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Payment> all() {
        return service.all();
    }

    @GetMapping("/{id}")
    public Payment get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/{id}/confirm-success")
    public Payment confirmSuccessful(@PathVariable Long id) {
        return service.confirmSuccessful(id);
    }

    @PostMapping("/{id}/confirm-failure")
    public Payment confirmFailed(
        @PathVariable Long id,
        @RequestBody PaymentFailureRequest request
    ) {
        return service.confirmFailed(id, request.reason());
    }
}
