package com.example.inventory.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="inventory_reservations",uniqueConstraints=@UniqueConstraint(columnNames="orderId"))
public class Reservation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  
 @Column(nullable=false,unique=true) private Long orderId;
  
 @Column(nullable=false) private Long customerId;
  
 @Enumerated(EnumType.STRING) @Column(nullable=false) private ReservationStatus status;
  
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
  
 public Reservation(){}
  
 public Reservation(Long orderId,Long customerId,ReservationStatus status){this.orderId=orderId;this.customerId=customerId;this.status=status;}
  
 public Long getId(){return id;}
 public Long getOrderId(){return orderId;} public Long getCustomerId(){return customerId;}
 public ReservationStatus getStatus(){return status;} 
 public void setStatus(ReservationStatus v){status=v;}
}
