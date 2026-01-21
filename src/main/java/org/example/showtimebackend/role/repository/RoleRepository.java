package org.example.showtimebackend.role.repository;

import org.example.showtimebackend.role.entity.RoleEntity;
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

    Page<RoleEntity> findByStudioId(UUID studioId, Pageable pageable);

    Optional<RoleEntity> findByIdAndStudioId(UUID id, UUID studioId);

    Optional<RoleEntity> findByNameAndStudioId(String name, UUID studioId);

    boolean existsByNameAndStudioId(String name, UUID studioId);

    @Query("SELECT r FROM RoleEntity r LEFT JOIN FETCH r.permissions WHERE r.id IN :ids AND r.studio.id = :studioId")
    Set<RoleEntity> findByIdInAndStudioIdWithPermissions(@Param("ids") Set<UUID> ids, @Param("studioId") UUID studioId);
}
