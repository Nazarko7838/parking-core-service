package com.nh.parking.controller;

import java.util.List;

import com.nh.parking.dto.ParkingSessionRequestDto;
import com.nh.parking.dto.ParkingSessionResponseDto;
import com.nh.parking.dto.ParkingSpaceRequestDto;
import com.nh.parking.dto.ParkingSpaceResponseDto;
import com.nh.parking.dto.TariffRequestDto;
import com.nh.parking.dto.TariffResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.nh.parking.service.ParkingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    // --- ТАРИФИ ТА КЛІЄНТИ ---
    @PostMapping("/tariffs")
    @ResponseStatus(HttpStatus.CREATED)
    public TariffResponseDto createTariff(@Valid @RequestBody TariffRequestDto tariff) {
        return parkingService.createTariff(tariff);
    }

    // --- ПАРКОМІСЦЯ (CRUD) ---
    @PostMapping("/spaces")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSpaceResponseDto createSpace(@Valid @RequestBody ParkingSpaceRequestDto space) {
        return parkingService.createSpace(space);
    }

    @GetMapping("/spaces")
    public List<ParkingSpaceResponseDto> getAllSpaces() {
        return parkingService.getAllSpaces();
    }

    @GetMapping("/spaces/{id}")
    public ParkingSpaceResponseDto getSpaceById(@PathVariable Long id) {
        return parkingService.getSpaceById(id);
    }

    // Оновлення ресурсу (PUT)
    @PutMapping("/spaces/{id}")
    public ParkingSpaceResponseDto updateSpace(@PathVariable Long id, @Valid @RequestBody ParkingSpaceRequestDto space) {
        return parkingService.updateSpace(id, space);
    }

    // Видалення ресурсу (DELETE)
    @DeleteMapping("/spaces/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Повертає 204 No Content при успішному видаленні
    public void deleteSpace(@PathVariable Long id) {
        parkingService.deleteSpace(id);
    }

    // --- СЕСІЇ ---
    @PostMapping("/sessions/start")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSessionResponseDto startSession(@Valid @RequestBody ParkingSessionRequestDto sessionDto) {
        return parkingService.startSession(sessionDto);
    }

    @PostMapping("/sessions/{sessionId}/end")
    public ParkingSessionResponseDto endSession(@PathVariable Long sessionId) {
        return parkingService.endSession(sessionId);
    }
}