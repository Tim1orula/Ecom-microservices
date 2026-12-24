package com.example.order.service;
import com.example.order.dto.*;
import com.example.order.entity.*;
import com.example.order.messaging.*;
import com.example.order.messaging.OrderEvents.*;
import com.example.order.repository.OrderRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Qualifier;

import java.math.BigDecimal;
import java.util.*;

@Service public class OrderService {
 private final OrderRepository repo;
 private final RestClient customerClient;
 private final RestClient inventoryClient; private final OrderEventPublisher publisher;
  
 public OrderService(OrderRepository r,@Qualifier("customerRestClient")RestClient c,@Qualifier("inventoryRestClient")RestClient inventoryClient,OrderEventPublisher p){
   repo=r;
   customerClient=c;
   this.inventoryClient=inventoryClient;publisher=p;
 }
  
 @Transactional 
 public Order create(CreateOrderRequest request){
   
  if(request.customerId()==null||request.items()==null||request.items().isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"customerId and at least one item are required");
   
  verifyCustomer(request.customerId());
  Order order=new Order(request.customerId());
  BigDecimal total=BigDecimal.ZERO;
  for(OrderItemRequest item:request.items()){
   if(item.productId()==null||item.quantity()==null||item.quantity()<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Add the productId of the item and quantity must be atleast one");
    
   ProductResponse product;
   try{
     product=inventoryClient.get()
                            .uri("/api/inventory/products/{id}",item.productId())
                         .retrieve()
                         .body(ProductResponse.class);
   }
   catch(RestClientException ex){
     throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Unable to retrieve product "+item.productId());
   }
   if(product==null)throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Invalid Inventory Service response");
   if(item.quantity()>product.availableQuantity()){
     throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "Insufficient stock for product " + item.productId()+ ": requested " + item.quantity() + ", available " + product.availableQuantity());
   }
   order.addItem(new OrderItem(item.productId(),item.quantity()));
   total=total.add(product.price().multiply(BigDecimal.valueOf(item.quantity())));
  }
  order.setTotalAmount(total);
  Order saved=repo.save(order);
  afterCommit(() -> publisher.orderCreated(saved));
  return saved;
 }
  
 private void verifyCustomer(Long id){
  try{
    CustomerResponse c=customerClient
                       .get()
                       .uri("/api/customers/{id}",id)
                       .retrieve()
                       .body(CustomerResponse.class);
   if(c==null)throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Invalid Customer Service response");
    
   if(!c.active())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Customer is inactive");
  }
  catch(HttpClientErrorException.NotFound e){
    throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer "+id+" not found");
  }
  catch(RestClientException e){
    throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Unable to verify customer");
  }
 }
  
 private void afterCommit(Runnable action){
  if(TransactionSynchronizationManager.isSynchronizationActive()){
   TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){
    @Override public void afterCommit(){action.run();}
   });
  } else action.run();
 }
  
 public Order get(Long id){
   return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order "+id+" not found"));
 }
 public List<Order> all(){return repo.findAll();}

  //after inventory service publishes that the order was reserved
 @Transactional
 public void inventoryReserved(InventoryReservedEvent e){
  Order order=repo.findById(e.orderId()).orElse(null);
  if(order==null||order.getStatus()!=OrderStatus.PENDING_INVENTORY)return;
  order.setStatus(OrderStatus.PENDING_PAYMENT);
  repo.save(order);
  afterCommit(() -> publisher.requestPayment(order));//consumed by payment service
 }
  //inventory didn't reserve the order
 @Transactional public void inventoryFailed(InventoryReservationFailedEvent e){
  Order order=repo.findById(e.orderId()).orElse(null);
  if(order==null||order.getStatus()!=OrderStatus.PENDING_INVENTORY)return;
  order.setStatus(OrderStatus.FAILED);
  order.setFailureReason(e.reason());
  repo.save(order);
  afterCommit(() -> publisher.orderFailed(order));
 }
  //payment service has already recorder payment
 @Transactional public void paymentSucceeded(PaymentSuccessfulEvent e){
  Order order=repo.findById(e.orderId()).orElse(null);if(order==null||order.getStatus()!=OrderStatus.PENDING_PAYMENT)return;
  order.setStatus(OrderStatus.CONFIRMED);order.setPaymentId(e.paymentId());repo.save(order);
  afterCommit(() -> publisher.orderConfirmed(order));
 }
 
  //payment failed
 @Transactional public void paymentFailed(PaymentFailedEvent e){
  Order order=repo.findById(e.orderId()).orElse(null);
  if(order==null||order.getStatus()==OrderStatus.CONFIRMED||order.getStatus()==OrderStatus.FAILED)return;
  order.setStatus(OrderStatus.FAILED);order.setFailureReason(e.reason());
  repo.save(order);
  afterCommit(() -> publisher.orderFailed(order));
 }
}
