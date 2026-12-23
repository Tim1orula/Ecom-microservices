package com.example.inventory.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.*;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
 @Bean @LoadBalanced 
 public RestClient.Builder restClientBuilder(){
   return RestClient.builder();
 }
 @Bean 
 public RestClient customerRestClient(RestClient.Builder b){
   return b.baseUrl("http://CUSTOMER-SERVICE").build();
 }
}
