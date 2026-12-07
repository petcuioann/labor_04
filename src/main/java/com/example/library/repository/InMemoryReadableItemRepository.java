package com.example.library.repository;

import com.example.library.model.ReadableItem;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryReadableItemRepository extends InMemoryRepository<ReadableItem> {}
