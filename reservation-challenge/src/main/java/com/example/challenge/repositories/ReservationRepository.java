package com.example.challenge.repositories;


import com.example.challenge.ENUM.ReservationStatus;
import com.example.challenge.models.Reservation;

import com.example.challenge.models.Ressource;
import com.example.challenge.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {


    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
            "WHERE r.resource = :resource " +
            "AND r.status = com.example.challenge.ENUM.ReservationStatus.CONFIRMED " +
            "AND r.endTime > :start AND r.start < :endTime")
    boolean existsConflict(@Param("resource") Ressource resource,
                           @Param("start") LocalDateTime start,
                           @Param("endTime") LocalDateTime endTime);


    long countByUserAndStatusAndEndTimeAfter(
            User user,
            ReservationStatus status,
            LocalDateTime now
    );

    List<Reservation> findByResourceId(Long resourceId);
}