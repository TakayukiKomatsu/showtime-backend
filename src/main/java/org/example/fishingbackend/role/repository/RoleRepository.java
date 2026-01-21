package org.example.fishingbackend.role.repository;

import org.example.fishingbackend.role.entity.RoleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {

    Page<RoleEntity> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<RoleEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<RoleEntity> findByNameAndOrganizationId(String name, UUID organizationId);

    boolean existsByNameAndOrganizationId(String name, UUID organizationId);

    @Query("SELECT r FROM RoleEntity r LEFT JOIN FETCH r.permissions WHERE r.id IN :ids AND r.organization.id = :orgId")
    Set<RoleEntity> findByIdInAndOrganizationIdWithPermissions(@Param("ids") Set<UUID> ids, @Param("orgId") UUID organizationId);
}
