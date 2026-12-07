package com.example.library.repository;

import com.example.library.model.Loan;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class LoanRepository extends InFileRepository<Loan> {
    public LoanRepository() { super("src/main/resources/data/loans.json", Loan.class); }
}
