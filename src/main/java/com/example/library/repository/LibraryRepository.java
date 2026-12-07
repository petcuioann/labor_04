package com.example.library.repository;

import com.example.library.model.Library;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class LibraryRepository extends InFileRepository<Library> {
    public LibraryRepository() { super("src/main/resources/data/libraries.json", Library.class); }
}
