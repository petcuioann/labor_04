package com.example.library.repository;

import com.example.library.model.Loan;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryLoanRepository extends InMemoryRepository<Loan> {}
