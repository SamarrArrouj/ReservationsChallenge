package com.example.challenge.services;

import com.example.challenge.ENUM.ReservationStatus;

import com.example.challenge.models.Reservation;

import com.example.challenge.models.Ressource;
import com.example.challenge.models.User;
import com.example.challenge.repositories.ReservationRepository;

import com.example.challenge.repositories.RessourceRepository;
import com.example.challenge.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final UserRepository userRepository;
    private final RessourceRepository resourceRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              UserRepository userRepository,
                              RessourceRepository resourceRepository) {
        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Reservation createReservation(Long userId, Long resourceId, LocalDateTime start, LocalDateTime endTime) {
        // Validation
        if (start == null || endTime == null || !start.isBefore(endTime)) {
            throw new IllegalArgumentException("Start must be before end");
        }
        if (start.isBefore(LocalDateTime.now().plusHours(1))) {
            throw new IllegalArgumentException("Reservation must be at least 1 hour in advance");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Ressource ressource = resourceRepository.findById(resourceId)
                .orElseThrow(() -> new RuntimeException("Resource not found"));


        if (reservationRepository.existsConflict(ressource, start, endTime)) {
            throw new IllegalStateException("Resource already reserved during this period");
        }


        long activeCount = reservationRepository.countByUserAndStatusAndEndTimeAfter(user, ReservationStatus.CONFIRMED, LocalDateTime.now());
        if (activeCount >= 5) {
            throw new IllegalStateException("User has reached max 5 active reservations");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setResource(ressource);
        reservation.setStart(start);
        reservation.setEndTime(endTime);
        reservation.setStatus(ReservationStatus.CONFIRMED);

        return reservationRepository.save(reservation);
    }

    public Iterable<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    public Iterable<Reservation> getReservationsByResource(Long resourceId) {
        return reservationRepository.findByResourceId(resourceId);
    }
}