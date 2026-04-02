package com.nh.parking.dto;

public record ParkingSpaceResponseDto(
    Long id,
    String number,
    boolean occupied,
    TariffResponseDto tariff
) {}
