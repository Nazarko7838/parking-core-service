package com.nh.parking.dto;



public record PaymentRequestDTO (
    long sessionId,
    double amount
) {}
