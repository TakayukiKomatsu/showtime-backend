package org.example.showtimebackend.user.repository;

import org.example.showtimebackend.user.entity.UserEntity;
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

    Page<UserEntity> findByStudioId(UUID studioId, Pageable pageable);

    Page<UserEntity> findByStudioIdAndActiveTrue(UUID studioId, Pageable pageable);

    Optional<UserEntity> findByIdAndStudioId(UUID id, UUID studioId);

    Optional<UserEntity> findByEmailAndStudioId(String email, UUID studioId);

    boolean existsByEmailAndStudioId(String email, UUID studioId);

    @Query("SELECT u FROM UserEntity u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.email = :email AND u.studio.id = :studioId")
    Optional<UserEntity> findByEmailAndStudioIdWithRolesAndPermissions(@Param("email") String email, @Param("studioId") UUID studioId);

    @Query("SELECT u FROM UserEntity u LEFT JOIN FETCH u.roles r LEFT JOIN FETCH r.permissions WHERE u.id = :id")
    Optional<UserEntity> findByIdWithRolesAndPermissions(@Param("id") UUID id);
}
