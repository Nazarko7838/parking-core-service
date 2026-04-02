package com.nh.parking.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.nh.parking.dto.ParkingSessionRequestDto;
import com.nh.parking.dto.ParkingSessionResponseDto;
import com.nh.parking.dto.ParkingSpaceRequestDto;
import com.nh.parking.dto.ParkingSpaceResponseDto;
import com.nh.parking.dto.TariffRequestDto;
import com.nh.parking.dto.TariffResponseDto;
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
    public TariffResponseDto createTariff(TariffRequestDto tariffDto) {
        Tariff tariff = new Tariff();
        tariff.setName(tariffDto.name());
        tariff.setPricePerHour(tariffDto.pricePerHour());
        Tariff saved = tariffRepository.save(tariff);
        return mapTariffToDto(saved);
    }

    // --- ПАРКОМІСЦЯ (CRUD) ---
    public ParkingSpaceResponseDto createSpace(ParkingSpaceRequestDto spaceDto) {
        ParkingSpace space = new ParkingSpace();
        space.setNumber(spaceDto.number());
        space.setOccupied(spaceDto.occupied());

        if (spaceDto.tariffId() != null) {
            Tariff tariff = tariffRepository.findById(spaceDto.tariffId())
                    .orElseThrow(() -> new ResourceNotFoundException("Тариф з таким ID не знайдено"));
            space.setTariff(tariff);
        }
        ParkingSpace saved = spaceRepository.save(space);
        return mapParkingSpaceToDto(saved);
    }

    public List<ParkingSpaceResponseDto> getAllSpaces() {
        return spaceRepository.findAll()
                .stream()
                .map(this::mapParkingSpaceToDto)
                .collect(Collectors.toList());
    }

    public ParkingSpaceResponseDto getSpaceById(Long id) {
        ParkingSpace space = spaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Паркомісце з ID " + id + " не знайдено"));
        return mapParkingSpaceToDto(space);
    }

    @Transactional
    public ParkingSpaceResponseDto updateSpace(Long id, ParkingSpaceRequestDto spaceDto) {
        ParkingSpace existingSpace = spaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Паркомісце з ID " + id + " не знайдено"));

        existingSpace.setNumber(spaceDto.number());
        existingSpace.setOccupied(spaceDto.occupied());

        if (spaceDto.tariffId() != null) {
            Tariff tariff = tariffRepository.findById(spaceDto.tariffId())
                    .orElseThrow(() -> new ResourceNotFoundException("Тариф не знайдено"));
            existingSpace.setTariff(tariff);
        }
        ParkingSpace saved = spaceRepository.save(existingSpace);
        return mapParkingSpaceToDto(saved);
    }

    @Transactional
    public void deleteSpace(Long id) {
        ParkingSpace space = spaceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Паркомісце з ID " + id + " не знайдено"));
        spaceRepository.delete(space);
    }

    // --- БІЗНЕС-ЛОГІКА: СЕСІЇ ТА ПЛАТЕЖІ ---
    @Transactional
    public ParkingSessionResponseDto startSession(ParkingSessionRequestDto sessionDto) {
        ParkingSpace space = spaceRepository.findById(sessionDto.spaceId())
                .orElseThrow(() -> new ResourceNotFoundException("Паркомісце не знайдено"));

        if (space.isOccupied()) {
            throw new ParkingBusinessException("Це місце вже зайняте!");
        }

        Long clientId = sessionDto.clientId();

        // Validate that client exists in the user service
        userServiceClient.getClientById(clientId);

        space.setOccupied(true);
        spaceRepository.save(space);

        ParkingSession session = new ParkingSession();
        session.setParkingSpace(space);
        session.setClientId(clientId);
        session.setStartTime(LocalDateTime.now());
        session.setStatus("ACTIVE");

        ParkingSession saved = sessionRepository.save(session);
        return mapParkingSessionToDto(saved);
    }

    @Transactional
    public ParkingSessionResponseDto endSession(Long sessionId) {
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

        ParkingSession saved = sessionRepository.save(session);
        return mapParkingSessionToDto(saved);
    }

    // --- MAPPER METHODS ---
    private TariffResponseDto mapTariffToDto(Tariff tariff) {
        if (tariff == null) return null;
        return new TariffResponseDto(tariff.getId(), tariff.getName(), tariff.getPricePerHour());
    }

    private ParkingSpaceResponseDto mapParkingSpaceToDto(ParkingSpace space) {
        if (space == null) return null;
        return new ParkingSpaceResponseDto(
                space.getId(),
                space.getNumber(),
                space.isOccupied(),
                mapTariffToDto(space.getTariff())
        );
    }

    private ParkingSessionResponseDto mapParkingSessionToDto(ParkingSession session) {
        if (session == null) return null;
        return new ParkingSessionResponseDto(
                session.getId(),
                session.getParkingSpace().getId(),
                session.getClientId(),
                session.getStartTime(),
                session.getEndTime(),
                session.getTotalCost(),
                session.getStatus()
        );
    }
}