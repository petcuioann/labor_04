package com.example.library.repository;

import com.example.library.model.BookAuthor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MySqlBookAuthorRepository extends JpaCrudRepositoryAdapter<BookAuthor> {
    public MySqlBookAuthorRepository(JpaBookAuthorRepository jpaRepository) { super(jpaRepository); }
}
