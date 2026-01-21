package org.example.fishingbackend.organization.repository;

import org.example.fishingbackend.organization.entity.OrganizationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrganizationRepository extends JpaRepository<OrganizationEntity, UUID> {

    Optional<OrganizationEntity> findBySlug(String slug);

    Optional<OrganizationEntity> findByName(String name);

    boolean existsBySlug(String slug);

    boolean existsByName(String name);
}
