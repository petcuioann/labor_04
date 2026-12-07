package com.example.library.repository;

import com.example.library.model.Publication;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("file")
public class PublicationRepository extends InFileRepository<Publication> {
    public PublicationRepository() { super("src/main/resources/data/publications.json", Publication.class); }
}
