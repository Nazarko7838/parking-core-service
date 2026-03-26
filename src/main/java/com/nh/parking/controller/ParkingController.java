package com.nh.parking.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.nh.parking.model.ParkingSession;
import com.nh.parking.model.ParkingSpace;
import com.nh.parking.model.Tariff;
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
    public Tariff createTariff(@Valid @RequestBody Tariff tariff) {
        return parkingService.createTariff(tariff);
    }

    // --- ПАРКОМІСЦЯ (CRUD) ---
    @PostMapping("/spaces")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSpace createSpace(@Valid @RequestBody ParkingSpace space) {
        return parkingService.createSpace(space);
    }

    @GetMapping("/spaces")
    public List<ParkingSpace> getAllSpaces() {
        return parkingService.getAllSpaces();
    }

    @GetMapping("/spaces/{id}")
    public ParkingSpace getSpaceById(@PathVariable Long id) {
        return parkingService.getSpaceById(id);
    }

    // НОВЕ: Оновлення ресурсу (PUT)
    @PutMapping("/spaces/{id}")
    public ParkingSpace updateSpace(@PathVariable Long id, @Valid @RequestBody ParkingSpace space) {
        return parkingService.updateSpace(id, space);
    }

    // НОВЕ: Видалення ресурсу (DELETE)
    @DeleteMapping("/spaces/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // Повертає 204 No Content при успішному видаленні
    public void deleteSpace(@PathVariable Long id) {
        parkingService.deleteSpace(id);
    }

    // --- СЕСІЇ ---
    @PostMapping("/sessions/start")
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingSession startSession(@RequestParam Long spaceId, @RequestParam Long clientId) {
        return parkingService.startSession(spaceId, clientId);
    }

    @PostMapping("/sessions/{sessionId}/end")
    public ParkingSession endSession(@PathVariable Long sessionId) {
        return parkingService.endSession(sessionId);
    }
}