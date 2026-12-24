package com.example.cart.dto.request;
import java.util.List;
public record CreateOrderRequest(Long customerId,List<OrderItemRequest> items){ public record OrderItemRequest(Long productId,Integer quantity){} }
