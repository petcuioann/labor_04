package com.example.library.repository;

import com.example.library.model.Library;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryLibraryRepository extends InMemoryRepository<Library> {}
