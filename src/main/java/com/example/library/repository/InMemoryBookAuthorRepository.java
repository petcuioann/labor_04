package com.example.library.repository;

import com.example.library.model.BookAuthor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryBookAuthorRepository extends InMemoryRepository<BookAuthor> {}
