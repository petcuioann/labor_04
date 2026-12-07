package com.example.library.repository;

import com.example.library.model.Author;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("mysql")
public interface JpaAuthorRepository extends JpaRepository<Author, String> {}
