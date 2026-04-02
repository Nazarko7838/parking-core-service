package com.nh.parking.dto;

public record TariffResponseDto(
    Long id,
    String name,
    double pricePerHour
) {}
