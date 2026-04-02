package com.nh.parking.dto;

import jakarta.validation.constraints.NotBlank;

public record ParkingSpaceRequestDto(
    @NotBlank(message = "Номер місця не може бути порожнім")
    String number,

    boolean occupied,

    Long tariffId
) {}
