package com.example.library.repository;

import com.example.library.model.BookAuthor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class BookAuthorRepository extends InFileRepository<BookAuthor> {
    public BookAuthorRepository() { super("src/main/resources/data/book_authors.json", BookAuthor.class); }
}
