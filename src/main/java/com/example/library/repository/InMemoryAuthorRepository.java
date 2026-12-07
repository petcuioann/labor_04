package com.example.library.repository;

import com.example.library.model.Author;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryAuthorRepository extends InMemoryRepository<Author> {}
