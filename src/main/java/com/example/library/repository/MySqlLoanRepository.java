package com.example.library.repository;

import com.example.library.model.Loan;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MySqlLoanRepository extends JpaCrudRepositoryAdapter<Loan> {
    public MySqlLoanRepository(JpaLoanRepository jpaRepository) { super(jpaRepository); }
}
