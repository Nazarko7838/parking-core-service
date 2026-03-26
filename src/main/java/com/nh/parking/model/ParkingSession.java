package com.nh.parking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "parking_sessions")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParkingSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "space_id")
    private ParkingSpace parkingSpace;

    private Long clientId;

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private double totalCost;
    private String status; // "ACTIVE" або "COMPLETED"
}