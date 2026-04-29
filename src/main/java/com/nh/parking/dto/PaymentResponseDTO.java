package com.nh.parking.dto;

import java.time.LocalDateTime;

public record PaymentResponseDTO(
    long sessionId,
    double amount,
    LocalDateTime paymentTime,
    String status
) {}
