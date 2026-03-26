package com.nh.parking.dto;

public record ClientDto(
    Long id, 
    String firstName, 
    String lastName, 
    String licensePlate
) {}