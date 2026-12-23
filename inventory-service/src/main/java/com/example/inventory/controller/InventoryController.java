package com.example.inventory.controller;
import com.example.inventory.dto.ProductRequest;
import com.example.inventory.entity.Product;
import com.example.inventory.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController @RequestMapping("/api/inventory/products")
public class InventoryController {
 private final InventoryService service; 
 
 public InventoryController(InventoryService s){service=s;}
  
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Product create(@Valid @RequestBody ProductRequest r){return service.create(r);}
  
 @GetMapping public List<Product> all(){return service.all();}
  
 @GetMapping("/{id}") public Product get(@PathVariable Long id){return service.get(id);}
  
 @PutMapping("/{id}") public Product update(@PathVariable Long id,@Valid @RequestBody ProductRequest r){return service.update(id,r);}
  
 @PostMapping("/{id}/stock") public void addStock(@PathVariable Long id,@RequestParam int quantity){service.addStock(id,quantity);}
  
 @PatchMapping("/{id}")
 public Product patch(
        @PathVariable Long id,
         @Valid @RequestBody ProductRequest request
) {
    return service.patch(id, request);
}
}
