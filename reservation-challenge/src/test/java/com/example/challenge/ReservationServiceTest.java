package com.example.challenge;

import com.example.challenge.ENUM.ReservationStatus;
import com.example.challenge.models.Reservation;
import com.example.challenge.models.Ressource;
import com.example.challenge.models.User;
import com.example.challenge.repositories.RessourceRepository;
import com.example.challenge.repositories.UserRepository;
import com.example.challenge.services.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
public class ReservationServiceTest {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RessourceRepository ressourceRepository;

    @Test
    void shouldCreateReservationWhenValid() {

        User userInput = new User();
        userInput.setName("Samar");
        userInput.setEmail("samar@test.com");
        User savedUser = userRepository.save(userInput);


        Ressource ressourceInput = new Ressource();
        ressourceInput.setName("Salle A");
        Ressource savedRessource = ressourceRepository.save(ressourceInput);

        LocalDateTime now = LocalDateTime.now().plusHours(2);
        Reservation res = reservationService.createReservation(
                savedUser.getId(),
                savedRessource.getId(),
                now,
                now.plusHours(1)
        );

        assertNotNull(res.getId());
        assertEquals(ReservationStatus.CONFIRMED, res.getStatus());
    }

    @Test
    void shouldRejectOverlappingReservation() {

        User user1Input = new User();
        user1Input.setName("A");
        user1Input.setEmail("a@test.com");
        User savedUser1 = userRepository.save(user1Input);


        User user2Input = new User();
        user2Input.setName("B");
        user2Input.setEmail("b@test.com");
        User savedUser2 = userRepository.save(user2Input);


        Ressource ressourceInput = new Ressource();
        ressourceInput.setName("PC1");
        Ressource savedRessource = ressourceRepository.save(ressourceInput);

        LocalDateTime now = LocalDateTime.now().plusHours(2);


        reservationService.createReservation(savedUser1.getId(), savedRessource.getId(), now, now.plusHours(1));


        assertThrows(IllegalStateException.class, () -> {
            reservationService.createReservation(savedUser2.getId(), savedRessource.getId(), now, now.plusHours(1));
        });
    }
}