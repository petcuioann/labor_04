package com.example.library.repository;

import com.example.library.model.Publication;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MySqlPublicationRepository extends JpaCrudRepositoryAdapter<Publication> {
    public MySqlPublicationRepository(JpaPublicationRepository jpaRepository) { super(jpaRepository); }
}
