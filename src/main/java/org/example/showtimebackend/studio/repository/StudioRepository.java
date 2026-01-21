package org.example.showtimebackend.studio.repository;

import org.example.showtimebackend.studio.entity.StudioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudioRepository extends JpaRepository<StudioEntity, UUID> {

    Optional<StudioEntity> findBySlug(String slug);

    Optional<StudioEntity> findByName(String name);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);
}
