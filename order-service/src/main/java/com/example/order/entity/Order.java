package com.example.order.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity @Table(name="orders")
public class Order {
  
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  
 @Column(nullable=false) private Long customerId;
  
 @Column(nullable=false,precision=19,scale=2)
 private BigDecimal totalAmount;
  
 @Enumerated(EnumType.STRING)
 @Column(nullable=false) 
 private OrderStatus status;
  
 private String failureReason;
 private Long paymentId;
 private LocalDateTime createdAt=LocalDateTime.now();
  
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER)
 private List<OrderItem> items=new ArrayList<>();
  
 public Order(){}
  
 public Order(Long customerId){this.customerId=customerId;this.status=OrderStatus.PENDING_INVENTORY;}
  
 public void addItem(OrderItem item){items.add(item);item.setOrder(this);}
  
 public Long getId(){return id;}
 public Long getCustomerId(){return customerId;} 
 public BigDecimal getTotalAmount(){return totalAmount;}
 public void setTotalAmount(BigDecimal v){totalAmount=v;}
 public OrderStatus getStatus(){return status;} 
 public void setStatus(OrderStatus v){status=v;}
 public String getFailureReason(){return failureReason;} 
 public void setFailureReason(String v){failureReason=v;}
 public Long getPaymentId(){return paymentId;}
 public void setPaymentId(Long v){paymentId=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
 public List<OrderItem> getItems(){return items;}
}
