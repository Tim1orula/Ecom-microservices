package com.example.cart.client;
import com.example.cart.dto.request.CreateOrderRequest; 
import com.example.cart.dto.response.OrderResponse; 

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping; 
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name="order-service",path="/api/orders")
public interface OrderClient { @PostMapping OrderResponse createOrder(@RequestBody CreateOrderRequest request); }
