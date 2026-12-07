package com.example.library.repository;

import com.example.library.model.ReadableItem;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

@Profile("mysql")
public interface JpaReadableItemRepository extends JpaRepository<ReadableItem, String> {}
