package com.example.cart.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Entity
@Table(name="carts", uniqueConstraints=@UniqueConstraint(name="uk_cart_active_customer", columnNames="active_customer_id"), indexes={@Index(name="idx_cart_customer_status",columnList="customer_id,status"),@Index(name="idx_cart_order_id",columnList="order_id")})
public class Cart {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="customer_id",nullable=false) private Long customerId;
 @Column(name="active_customer_id",unique=true) private Long activeCustomerId;
 @Column(name="order_id",unique=true) private Long orderId;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private CartStatus status=CartStatus.ACTIVE;
 @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
 @Column(nullable=false) private LocalDateTime updatedAt=LocalDateTime.now();
 @OneToMany(mappedBy="cart",cascade=CascadeType.ALL,orphanRemoval=true) private List<CartItem> items=new ArrayList<>();
  
 public Cart() {}
  
 public Cart(Long customerId){
   this.customerId=customerId;
   this.activeCustomerId=customerId;
 }
  
 @PreUpdate 
 public void beforeUpdate(){
   updatedAt=LocalDateTime.now();
 }
 public void addItem(CartItem item){
   items.add(item);
   item.setCart(this);
 }
 public void removeItem(CartItem item){
   items.remove(item);
   item.setCart(null);
 }
 public void clearItems(){
   for(CartItem item:new ArrayList<>(items))removeItem(item);
 }
 public void beginCheckout(Long id){
   orderId=id;
   status=CartStatus.CHECKOUT_PENDING;activeCustomerId=null;
 }
 public void completeCheckout(){
   status=CartStatus.CHECKED_OUT;activeCustomerId=null;
 }
 public void restoreAfterFailedCheckout(){
   status=CartStatus.ACTIVE;activeCustomerId=customerId;orderId=null;
 }
 public void setStatus(CartStatus status){
   this.status=status;activeCustomerId=status==CartStatus.ACTIVE?customerId:null;
 }
 public Long getId(){return id;}
 public Long getCustomerId(){
   return customerId;
 } 
 public Long getActiveCustomerId(){
   return activeCustomerId;
 } 
 public Long getOrderId(){
   return orderId;
 } 
 public CartStatus getStatus(){
   return status;
 }
 public LocalDateTime getCreatedAt(){
   return createdAt;
 } 
 public LocalDateTime getUpdatedAt(){
   return updatedAt;
 } 
 public List<CartItem> getItems(){
   return items;
 }
}
