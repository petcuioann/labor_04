package com.example.library.repository;

import com.example.library.model.Reservation;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class ReservationRepository extends InFileRepository<Reservation> {
    public ReservationRepository() { super("src/main/resources/data/reservations.json", Reservation.class); }
}
