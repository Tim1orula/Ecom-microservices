package com.example.order.controller;

import com.example.order.dto.CreateOrderRequest;
import com.example.order.entity.Order;
import com.example.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController @RequestMapping("/api/orders")
public class OrderController {
 private final OrderService service; 

 public OrderController(OrderService s){service=s;}
  
 @PostMapping @ResponseStatus(HttpStatus.CREATED) 
 public Order create(@Valid @RequestBody CreateOrderRequest r){return service.create(r);}
  
 @GetMapping 
 public List<Order> all(){return service.all();}
  
 @GetMapping("/{id}") 
 public Order get(@PathVariable Long id){return service.get(id);}
}
