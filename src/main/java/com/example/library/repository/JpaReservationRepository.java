package com.example.library.repository;

import com.example.library.model.Reservation;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("mysql")
public interface JpaReservationRepository extends JpaRepository<Reservation, String> {}
