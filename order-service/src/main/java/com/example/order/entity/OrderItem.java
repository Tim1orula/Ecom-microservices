package com.example.order.entity;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity @Table(name="order_items")
public class OrderItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id") private Order order;
 @Column(nullable=false) private Long productId;
 @Column(nullable=false) private int quantity;
  
 public OrderItem(){}
  
 public OrderItem(Long productId,int quantity){this.productId=productId;this.quantity=quantity;}
  
 public Long getId(){return id;} @JsonIgnore public Order getOrder(){return order;} 
 public void setOrder(Order v){order=v;}
 public Long getProductId(){return productId;} 
 public int getQuantity(){return quantity;}
}
