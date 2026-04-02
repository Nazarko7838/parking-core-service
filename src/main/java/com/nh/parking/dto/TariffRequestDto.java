package com.nh.parking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record TariffRequestDto(
    @NotBlank(message = "Назва тарифу обов'язкова")
    String name,

    @Min(value = 1, message = "Ціна повинна бути більше 0")
    double pricePerHour
) {}
