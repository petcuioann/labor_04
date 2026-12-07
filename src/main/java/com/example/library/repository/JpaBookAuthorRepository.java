package com.example.library.repository;

import com.example.library.model.BookAuthor;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("mysql")
public interface JpaBookAuthorRepository extends JpaRepository<BookAuthor, String> {}
