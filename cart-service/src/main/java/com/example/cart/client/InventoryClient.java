package com.example.cart.client;

import com.example.cart.dto.response.ProductResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "inventory-service", path = "/api/inventory/products")
public interface InventoryClient {

    @GetMapping("/{id}")
    ProductResponse getProduct(@PathVariable("id") Long id);
}
