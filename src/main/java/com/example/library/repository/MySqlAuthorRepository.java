package com.example.library.repository;

import com.example.library.model.Author;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MySqlAuthorRepository extends JpaCrudRepositoryAdapter<Author> {
    public MySqlAuthorRepository(JpaAuthorRepository jpaRepository) { super(jpaRepository); }
}
