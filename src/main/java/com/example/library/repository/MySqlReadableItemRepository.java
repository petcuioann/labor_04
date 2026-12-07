package com.example.library.repository;

import com.example.library.model.ReadableItem;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MySqlReadableItemRepository extends JpaCrudRepositoryAdapter<ReadableItem> {
    public MySqlReadableItemRepository(JpaReadableItemRepository jpaRepository) { super(jpaRepository); }
}
