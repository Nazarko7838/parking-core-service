package com.nh.parking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.nh.parking.dto.ClientDto;

// The 'name' is used for service discovery (if you use Eureka later).
// The 'url' points to where your client-service is running locally.
@FeignClient(name = "client-service", url = "${client-service.url:http://localhost:8081}", configuration = FeignConfig.class)
public interface UserServiceClient {

    @GetMapping("/api/clients/{id}")
    ClientDto getClientById(@PathVariable("id") Long id);
    
}
