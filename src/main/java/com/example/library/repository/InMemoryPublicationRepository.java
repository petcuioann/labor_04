package com.example.library.repository;

import com.example.library.model.Publication;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryPublicationRepository extends InMemoryRepository<Publication> {}
