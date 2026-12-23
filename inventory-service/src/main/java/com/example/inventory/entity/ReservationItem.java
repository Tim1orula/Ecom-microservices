package com.example.inventory.entity;
import jakarta.persistence.*;

@Entity @Table(name="inventory_reservation_items")
public class ReservationItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  
 @Column(nullable=false) private Long orderId;
  
 @Column(nullable=false) private Long productId;
  
 @Column(nullable=false) private int quantity;
  
 public ReservationItem(){}
  
 public ReservationItem(Long o,Long p,int q){orderId=o;productId=p;quantity=q;}
  
 public Long getProductId(){return productId;} 
 public int getQuantity(){return quantity;}
}
