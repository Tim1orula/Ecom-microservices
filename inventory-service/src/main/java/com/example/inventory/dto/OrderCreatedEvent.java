package com.example.inventory.dto;
import java.util.List;
public record OrderCreatedEvent(Long orderId,Long customerId,List<OrderItemEvent> items){}
