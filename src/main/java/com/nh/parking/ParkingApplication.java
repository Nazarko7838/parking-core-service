package com.nh.parking;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ParkingApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(ParkingApplication.class, args);
    }

}
