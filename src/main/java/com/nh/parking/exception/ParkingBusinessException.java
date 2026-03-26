package com.nh.parking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST) // Автоматично дає статус 400
public class ParkingBusinessException extends RuntimeException {
    
    public ParkingBusinessException(String message) {
        super(message);
    }
}