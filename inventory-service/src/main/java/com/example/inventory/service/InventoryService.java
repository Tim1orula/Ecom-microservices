package com.example.inventory.service;

import com.example.inventory.dto.*;
import com.example.inventory.entity.*;
import com.example.inventory.messaging.*;
import com.example.inventory.messaging.InventoryPublisher.*;
import com.example.inventory.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@Service
public class InventoryService {
 private final ProductRepository products; private final ReservationRepository reservations;
 private final ReservationItemRepository reservationItems;
 private final RestClient customerClient; private final InventoryPublisher publisher;
 
  public InventoryService(ProductRepository p,ReservationRepository r,ReservationItemRepository ri,RestClient c,InventoryPublisher pub){products=p;reservations=r;reservationItems=ri;customerClient=c;publisher=pub;}
  
 public Product create(ProductRequest req){
  validateProduct(req);
  if(products.findBySku(req.sku()).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"SKU already exists");
  Product p=new Product(); 
  p.setSku(req.sku());
  p.setName(req.name());
  p.setDescription(req.description());
  p.setPrice(req.price());
  p.setAvailableQuantity(req.availableQuantity());
  return products.save(p);
 }
  
 public Product update(Long id,ProductRequest req){
  Product p=get(id);
  validateProduct(req);
  p.setSku(req.sku());
  p.setName(req.name());
  p.setDescription(req.description());
  p.setPrice(req.price());
  p.setAvailableQuantity(req.availableQuantity());
  return products.save(p);
 }
  
 @Transactional
 public Product patch(Long id, ProductRequest req) {
    Product p = get(id);

    if (req.sku() != null) {
        if (req.sku().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "SKU cannot be blank");
        }
        products.findBySku(req.sku()).ifPresent(existing -> {
            if (!existing.getId().equals(id))throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "SKU already exists");
            });
        p.setSku(req.sku());
    }
    if (req.name() != null) {
        if (req.name().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Name cannot be blank");
        }
        p.setName(req.name());
    }
    if (req.description() != null) {
        p.setDescription(req.description());
    }
    if (req.price() != null) {
        if (req.price().compareTo(BigDecimal.ZERO) <= 0)throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Price must be a positive number.");
        p.setPrice(req.price());
    }
    if (req.availableQuantity() != null) {
        if (req.availableQuantity() < 0)throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Quantity cannot be a negative number");
        p.setAvailableQuantity(req.availableQuantity());
    }
    return products.save(p);
 }

 public Product get(Long id){
   return products.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product "+id+" not found"));}
  
 public List<Product> all(){
   return products.findAll();}
  
 public void addStock(Long id,int quantity){
   if(quantity<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"quantity must be a positive number.");
   Product p=get(id);
   p.setAvailableQuantity(p.getAvailableQuantity()+quantity);products.save(p);}
  
 private void validateProduct(ProductRequest r){
  if(r.sku()==null||r.sku().isBlank()||r.name()==null||r.name().isBlank()||r.price()==null||r.price().compareTo(BigDecimal.ZERO)<=0||r.availableQuantity()==null||r.availableQuantity()<0)
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"sku, name, positive price and availableQuantity are required");
 }
 private void verifyCustomer(Long customerId){
  try {
   CustomerResponse c=customerClient.get().uri("/api/customers/{id}",customerId).retrieve().body(CustomerResponse.class);
   
   if(c==null)throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Invalid Customer Service response");
    
   if(!c.active())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Customer is inactive");
  } 
  catch(HttpClientErrorException.NotFound e){
    throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer "+customerId+" not found");
  }
  catch(RestClientException e){
    throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Unable to verify customer");
  }
 }
  
 @Transactional
 public void reserve(OrderCreatedEvent event){
  Optional<Reservation> prior=reservations.findByOrderId(event.orderId());
  if(prior.isPresent()){
   Reservation old=prior.get();
   if(old.getStatus()==ReservationStatus.RESERVED){
     //publish reservation event.
     publisher.reserved(event.orderId(),event.customerId(),toLines(event.items()));
     return;
   }
   if(old.getStatus()==ReservationStatus.RELEASED||old.getStatus()==ReservationStatus.REJECTED)return;
  }
  verifyCustomer(event.customerId());
  Map<Product,Integer> wanted=new LinkedHashMap<>();
  //requested quantity is null or negative ,,reject reservation.
  for(OrderItemEvent item:event.items()){
   if(item.quantity()==null||item.quantity()<=0) {
     publisher.failed(event.orderId(),event.customerId(),"Invalid item quantity");
     return;
   }
   Product p=products.findById(item.productId()).orElse(null);
   if(p==null){//product missing in the inventory,,reject reservation
     publisher.failed(event.orderId(),event.customerId(),"Product "+item.productId()+" not found");
     return;
   }
   wanted.merge(p,item.quantity(),Integer::sum);
  }
  for(var e:wanted.entrySet()){
    //checks each item in the order,,if requested quantity is higher than available reject reservation
    if(e.getKey().getAvailableQuantity()<e.getValue()){
      publisher.failed(event.orderId(),event.customerId(),"Insufficient stock for product "+e.getKey().getId());
    return;
   }
  }
  for(var e:wanted.entrySet()) {
  //reduce stock
   e.getKey().setAvailableQuantity(e.getKey().getAvailableQuantity()-e.getValue());
   reservationItems.save(new ReservationItem(event.orderId(),e.getKey().getId(),e.getValue()));
  }
  products.saveAll(wanted.keySet());
  reservations.save(new Reservation(event.orderId(),event.customerId(),ReservationStatus.RESERVED));
  afterCommit(() -> publisher.reserved(event.orderId(),event.customerId(),toLines(event.items())));
 }
  
 private void afterCommit(Runnable action){
  if(TransactionSynchronizationManager.isSynchronizationActive()){
   TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){
    @Override public void afterCommit(){action.run();}
   });
  } else action.run();
 }
  
 @Transactional
 public void release(Long orderId,String reason){
  Reservation r=reservations.findByOrderId(orderId).orElse(null);
  if(r==null||r.getStatus()!=ReservationStatus.RESERVED)return;
  for(ReservationItem item:reservationItems.findByOrderId(orderId)) {
   Product product=products.findById(item.getProductId()).orElse(null);
   if(product!=null) product.setAvailableQuantity(product.getAvailableQuantity()+item.getQuantity());
  }
  r.setStatus(ReservationStatus.RELEASED);
  reservations.save(r);
 }
 private List<InventoryLine> toLines(List<OrderItemEvent> items){return items.stream().map(i->new InventoryLine(i.productId(),i.quantity())).toList();}
}
