package com.example.library.repository;

import com.example.library.model.Reservation;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MySqlReservationRepository extends JpaCrudRepositoryAdapter<Reservation> {
    public MySqlReservationRepository(JpaReservationRepository jpaRepository) { super(jpaRepository); }
}
