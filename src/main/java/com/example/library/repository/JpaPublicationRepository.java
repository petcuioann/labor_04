package com.example.library.repository;

import com.example.library.model.Publication;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("mysql")
public interface JpaPublicationRepository extends JpaRepository<Publication, String> {}
