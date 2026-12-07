package com.example.library.repository;

import com.example.library.model.Reservation;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryReservationRepository extends InMemoryRepository<Reservation> {}
