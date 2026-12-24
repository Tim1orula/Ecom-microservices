package com.example.order.dto;
import java.math.BigDecimal;

public record ProductResponse(Long id,String sku,String name,String description,BigDecimal price,int availableQuantity){}
