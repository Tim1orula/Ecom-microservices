package com.example.cart.listener;

import com.example.cart.entity.*; 
import com.example.cart.event.*; 
import com.example.cart.repository.CartRepository; 

import org.springframework.amqp.rabbit.annotation.RabbitListener; 
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component 
public class OrderOutcomeListener {
  
 private final CartRepository carts; 
 
 public OrderOutcomeListener(CartRepository carts){
   this.carts=carts;
 }
  
 @RabbitListener(queues="cart.order-confirmed") 
@Transactional
public void confirmed(OrderConfirmedEvent event){
  if(event==null||event.orderId()==null)return;
  carts.findByOrderId(event.orderId()).ifPresent(cart->{if(cart.getStatus()==CartStatus.CHECKOUT_PENDING && event.orderId().equals(cart.getOrderId())){
    cart.completeCheckout();
    carts.save(cart);
 }});
}
  
 @RabbitListener(queues="cart.order-failed")
 @Transactional 
 public void failed(OrderFailedEvent event){
   if(event==null||event.orderId()==null)return; 
   carts.findByOrderId(event.orderId()).ifPresent(cart->{if(cart.getStatus()==CartStatus.CHECKOUT_PENDING&&event.orderId().equals(cart.getOrderId())){
     cart.restoreAfterFailedCheckout();carts.save(cart);
   }});
 }
}
