package com.example.library.repository;

import com.example.library.model.Identifiable;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public abstract class JpaCrudRepositoryAdapter<T extends Identifiable> implements CrudRepository<T> {
    private final JpaRepository<T, String> jpaRepository;

    protected JpaCrudRepositoryAdapter(JpaRepository<T, String> jpaRepository) { this.jpaRepository = jpaRepository; }

    @Override
    public T save(T entity) {
        if (entity == null) throw new IllegalArgumentException("Entity must not be null");
        if (entity.getId() == null || entity.getId().isBlank()) entity.setId(UUID.randomUUID().toString());
        else entity.setId(entity.getId().trim());
        return jpaRepository.save(entity);
    }

    @Override
    public List<T> findAll() { return jpaRepository.findAll(); }

    @Override
    public T findById(String id) {
        if (id == null || id.isBlank()) return null;
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public boolean delete(String id) {
        if (id == null || id.isBlank() || !jpaRepository.existsById(id)) return false;
        jpaRepository.deleteById(id);
        return true;
    }
}
