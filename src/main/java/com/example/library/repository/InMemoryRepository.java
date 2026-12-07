package com.example.library.repository;

import com.example.library.model.Identifiable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public abstract class InMemoryRepository<T extends Identifiable> implements CrudRepository<T> {
    private final Map<String, T> storage = Collections.synchronizedMap(new LinkedHashMap<>());

    @Override
    public synchronized T save(T entity) {
        if (entity == null) throw new IllegalArgumentException("Entity must not be null");
        String id = entity.getId();
        if (id == null || id.isBlank()) {
            do id = UUID.randomUUID().toString();
            while (storage.containsKey(id));
            entity.setId(id);
        } else {
            id = id.trim();
            entity.setId(id);
        }
        storage.put(id, entity);
        return entity;
    }

    @Override
    public synchronized List<T> findAll() { return new ArrayList<>(storage.values()); }

    @Override
    public synchronized T findById(String id) {
        if (id == null || id.isBlank()) return null;
        return storage.get(id);
    }

    @Override
    public synchronized boolean delete(String id) {
        if (id == null || id.isBlank()) return false;
        return storage.remove(id) != null;
    }
}
