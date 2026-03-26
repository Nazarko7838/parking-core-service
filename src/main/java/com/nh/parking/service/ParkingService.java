package com.nh.parking.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nh.parking.client.UserServiceClient;
import com.nh.parking.exception.ParkingBusinessException;
import com.nh.parking.exception.ResourceNotFoundException;
import com.nh.parking.model.ParkingSession;
import com.nh.parking.model.ParkingSpace;
import com.nh.parking.model.Payment;
import com.nh.parking.model.Tariff;
import com.nh.parking.repository.ParkingSessionRepository;
import com.nh.parking.repository.ParkingSpaceRepository;
import com.nh.parking.repository.PaymentRepository;
import com.nh.parking.repository.TariffRepository;

@Service
public class ParkingService {

    private final ParkingSpaceRepository spaceRepository;
    private final UserServiceClient userServiceClient;
    private final ParkingSessionRepository sessionRepository;
    private final TariffRepository tariffRepository;
    private final PaymentRepository paymentRepository;

    public ParkingService(ParkingSpaceRepository spaceRepository,
                          UserServiceClient userServiceClient,
                          ParkingSessionRepository sessionRepository,
                          TariffRepository tariffRepository,
                          PaymentRepository paymentRepository) {
        this.spaceRepository = spaceRepository;
        this.userServiceClient = userServiceClient;
        this.sessionRepository = sessionRepository;
        this.tariffRepository = tariffRepository;
        this.paymentRepository = paymentRepository;
    }

    // --- ТАРИФИ ТА КЛІЄНТИ ---
    public Tariff createTariff(Tariff tariff) {
        return tariffRepository.save(tariff);
    }

    // --- ПАРКОМІСЦЯ (CRUD) ---
    public ParkingSpace createSpace(ParkingSpace space) {
        if (space.getTariff() != null && space.getTariff().getId() != null) {
            Tariff tariff = tariffRepository.findById(space.getTariff().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Тариф з таким ID не знайдено"));
            space.setTariff(tariff);
        }
        return spaceRepository.save(space);
    }

    public List<ParkingSpace> getAllSpaces() {
        return spaceRepository.findAll();
    }

    public ParkingSpace getSpaceById(Long id) {
        return spaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Паркомісце з ID " + id + " не знайдено"));
    }

    @Transactional
    public ParkingSpace updateSpace(Long id, ParkingSpace updatedSpace) {
        ParkingSpace existingSpace = getSpaceById(id);
        existingSpace.setNumber(updatedSpace.getNumber());
        existingSpace.setOccupied(updatedSpace.isOccupied());
        
        if (updatedSpace.getTariff() != null) {
            Tariff tariff = tariffRepository.findById(updatedSpace.getTariff().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Тариф не знайдено"));
            existingSpace.setTariff(tariff);
        }
        return spaceRepository.save(existingSpace);
    }

    @Transactional
    public void deleteSpace(Long id) {
        ParkingSpace space = getSpaceById(id);
        spaceRepository.delete(space);
    }

    // --- БІЗНЕС-ЛОГІКА: СЕСІЇ ТА ПЛАТЕЖІ ---
    @Transactional
    public ParkingSession startSession(Long spaceId, Long clientId) {
        ParkingSpace space = getSpaceById(spaceId);
        if (space.isOccupied()) {
            throw new ParkingBusinessException("Це місце вже зайняте!");
        }

        // Validate that client exists in the user service
        userServiceClient.getClientById(clientId);

        space.setOccupied(true);
        spaceRepository.save(space);

        ParkingSession session = new ParkingSession();
        session.setParkingSpace(space);
        session.setClientId(clientId);
        session.setStartTime(LocalDateTime.now());
        session.setStatus("ACTIVE");

        return sessionRepository.save(session);
    }

    @Transactional
    public ParkingSession endSession(Long sessionId) {
        ParkingSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Сесію не знайдено"));

        if ("COMPLETED".equals(session.getStatus())) {
            throw new ParkingBusinessException("Ця сесія вже завершена!");
        }

        session.setEndTime(LocalDateTime.now());

        long hours = Duration.between(session.getStartTime(), session.getEndTime()).toHours();
        if (hours < 1) hours = 1;

        double price = session.getParkingSpace().getTariff() != null ? 
                       session.getParkingSpace().getTariff().getPricePerHour() : 50.0;

        session.setTotalCost(hours * price);
        session.setStatus("COMPLETED");

        ParkingSpace space = session.getParkingSpace();
        space.setOccupied(false);
        spaceRepository.save(space);

        Payment payment = new Payment();
        payment.setSession(session);
        payment.setAmount(session.getTotalCost());
        payment.setPaymentTime(LocalDateTime.now());
        payment.setStatus("SUCCESS");
        paymentRepository.save(payment);

        return sessionRepository.save(session);
    }
}