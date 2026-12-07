package com.example.library.repository;

import com.example.library.model.Library;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MySqlLibraryRepository extends JpaCrudRepositoryAdapter<Library> {
    public MySqlLibraryRepository(JpaLibraryRepository jpaRepository) { super(jpaRepository); }
}
