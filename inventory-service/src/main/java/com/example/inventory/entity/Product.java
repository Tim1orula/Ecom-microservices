package com.example.inventory.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name="products")
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) 
 private Long id;
  
 @Column(nullable=false,unique=true) private String sku;//stock keeping unit 
  
 @Column(nullable=false)
 private String name;
  
 @Column(length=2000)
 private String description;
  
 @Column(nullable=false,precision=19,scale=2) 
 private BigDecimal price;
  
 @Column(nullable=false) 
 private int availableQuantity;
  
 @Version private Long version;
  
 private LocalDateTime createdAt=LocalDateTime.now();
  
 public Product(){}
  
 public Long getId(){return id;} 
 public String getSku(){return sku;} 
 public void setSku(String v){sku=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getDescription(){return description;}
 public void setDescription(String v){description=v;}
 public BigDecimal getPrice(){return price;}
 public void setPrice(BigDecimal v){price=v;}
 public int getAvailableQuantity(){return availableQuantity;} 
 public void setAvailableQuantity(int v){availableQuantity=v;}
 public Long getVersion(){return version;} public LocalDateTime getCreatedAt(){return createdAt;}
}
