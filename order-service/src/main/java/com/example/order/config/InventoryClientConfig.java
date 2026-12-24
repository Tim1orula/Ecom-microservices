package com.example.order.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class InventoryClientConfig {
  
 @Bean public RestClient inventoryRestClient(RestClient.Builder builder){return builder.clone().baseUrl("http://INVENTORY-SERVICE").build();
  }
}
