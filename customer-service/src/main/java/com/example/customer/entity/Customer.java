package com.example.customer.entity;
import jakarta.persistence.*;
@Entity @Table(name="customers")
public class Customer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String name;
    @Column(unique=true, nullable=false) private String email;
    private boolean active=true;
  
    public Customer() {}
  
    public Customer(String name,String email){this.name=name;this.email=email;}
    
    public Long getId(){return id;} 
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public boolean isActive(){return active;} 
    public void setActive(boolean v){active=v;}
}
