package com.nh.parking.client;

import com.nh.parking.dto.PaymentRequestDTO;
import com.nh.parking.dto.PaymentResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "billing-service", url = "${billing-service.url:http://localhost:8081}", configuration = FeignConfig.class)
public interface BillingServiceClient {

    @PostMapping("/api/payments")
    PaymentResponseDTO processPayment(PaymentRequestDTO request);
}
