package org.example.showtimebackend.permission.repository;

import org.example.showtimebackend.permission.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface PermissionRepository extends JpaRepository<PermissionEntity, UUID> {

    Optional<PermissionEntity> findByName(String name);

    Set<PermissionEntity> findByNameIn(Set<String> names);

    boolean existsByName(String name);
}
