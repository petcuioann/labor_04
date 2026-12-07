package com.example.library.repository;

import com.example.library.model.Library;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("mysql")
public interface JpaLibraryRepository extends JpaRepository<Library, String> {}
