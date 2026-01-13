package com.example.challenge.controllers;

import com.example.challenge.models.Reservation;
import com.example.challenge.services.ReservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    public ResponseEntity<Reservation> createReservation(
            @RequestParam Long userId,
            @RequestParam Long resourceId,
            @RequestParam String start,
            @RequestParam String endTime) {

        LocalDateTime startDate = LocalDateTime.parse(start);
        LocalDateTime endDate = LocalDateTime.parse(endTime);

        Reservation reservation = reservationService.createReservation(userId, resourceId, startDate, endDate);
        return ResponseEntity.ok(reservation);
    }

    @GetMapping
    public ResponseEntity<Iterable<Reservation>> getAllReservations() {
        return ResponseEntity.ok(reservationService.getAllReservations());
    }

    @GetMapping("/resource/{resourceId}")
    public ResponseEntity<Iterable<Reservation>> getReservationsByResource(@PathVariable Long resourceId) {
        return ResponseEntity.ok(reservationService.getReservationsByResource(resourceId));
    }
}