package com.nh.parking.dto;

import java.time.LocalDateTime;

public record ParkingSessionResponseDto(
    Long id,
    Long parkingSpaceId,
    Long clientId,
    LocalDateTime startTime,
    LocalDateTime endTime,
    double totalCost,
    String status
) {}
