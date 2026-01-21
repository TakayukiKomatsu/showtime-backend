package org.example.fishingbackend.user.repository;

import org.example.fishingbackend.user.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Page<UserEntity> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<UserEntity> findByOrganizationIdAndActiveTrue(UUID organizationId, Pageable pageable);

    Optional<UserEntity> findByIdAndOrganizationId(UUID id, UUID organizationId);

    Optional<UserEntity> findByEmailAndOrganizationId(String email, UUID organizationId);

    boolean existsByEmailAndOrganizationId(String email, UUID organizationId);

    @Query("SELECT u FROM UserEntity u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.email = :email AND u.organization.id = :orgId")
    Optional<UserEntity> findByEmailAndOrganizationIdWithRolesAndPermissions(@Param("email") String email, @Param("orgId") UUID organizationId);

    @Query("SELECT u FROM UserEntity u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.id = :id")
    Optional<UserEntity> findByIdWithRolesAndPermissions(@Param("id") UUID id);
}
