package com.example.customer.service;
import com.example.customer.entity.Customer;
import com.example.customer.repository.CustomerRepository;
import com.example.customer.dto.CustomerRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
public class CustomerService {
    private final CustomerRepository repo;
  
    public CustomerService(CustomerRepository repo){this.repo=repo;}
  
    public Customer create(CustomerRequest c){
        if(c.name()==null||c.name().isBlank()||c.email()==null||c.email().isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"name and email are required");
        if(repo.existsByEmail(c.email())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
        Customer customer=new Customer(c.name(),c.email());
        customer.setActive(true);
      return repo.save(customer);
    }
  
    public Customer get(Long id){
      return repo.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer "+id+" not found"));}
  
    public List<Customer> all(){return repo.findAll();}
  
    public Customer update(Long id,CustomerRequest input){
        Customer c=get(id);
        if(input.name()!=null&&!input.name().isBlank()) c.setName(input.name());
        if(input.email()!=null&&!input.email().isBlank()&&!input.email().equals(c.getEmail())&&repo.existsByEmail(input.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already exists");
        if(input.email()!=null&&!input.email().isBlank()) c.setEmail(input.email());
        return repo.save(c);
    }
    public Customer active(Long id,boolean value){
      Customer c=get(id);
      c.setActive(value);
      return repo.save(c);
    }
}
