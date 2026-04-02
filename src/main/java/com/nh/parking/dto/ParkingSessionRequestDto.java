package com.nh.parking.dto;

import jakarta.validation.constraints.NotNull;

public record ParkingSessionRequestDto(
    @NotNull(message = "ID паркомісця обов'язково")
    Long spaceId,

    @NotNull(message = "ID клієнта обов'язково")
    Long clientId
) {}
