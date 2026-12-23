package com.example.customer.controller;
import com.example.customer.entity.Customer;
import com.example.customer.dto.CustomerRequest;
import com.example.customer.service.CustomerService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController @RequestMapping("/api/customers")
public class CustomerController {
  
    private final CustomerService service;
  
    public CustomerController(CustomerService service){this.service=service;}
  
    @PostMapping 
    @ResponseStatus(HttpStatus.CREATED) public Customer create(@Valid @RequestBody CustomerRequest c){return service.create(c);}
  
    @GetMapping("/{id}")
    public Customer get(@PathVariable Long id){return service.get(id);}
  
    @GetMapping 
    public List<Customer> all(){return service.all();}
  
    @PutMapping("/{id}") 
    public Customer update(@PathVariable Long id,@Valid @RequestBody CustomerRequest c){return service.update(id,c);}
  
    @PatchMapping("/{id}/active") 
    public Customer active(@PathVariable Long id,@RequestParam boolean active){return service.active(id,active);}

}
