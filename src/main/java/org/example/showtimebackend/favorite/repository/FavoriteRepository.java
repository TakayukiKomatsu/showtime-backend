package org.example.showtimebackend.favorite.repository;

import org.example.showtimebackend.favorite.entity.FavoriteEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface FavoriteRepository extends JpaRepository<FavoriteEntity, UUID> {

    Page<FavoriteEntity> findByUserId(UUID userId, Pageable pageable);

    Optional<FavoriteEntity> findByUserIdAndShowId(UUID userId, UUID showId);

    boolean existsByUserIdAndShowId(UUID userId, UUID showId);

    void deleteByUserIdAndShowId(UUID userId, UUID showId);

    @Query("SELECT f FROM FavoriteEntity f WHERE f.id = :id AND f.user.studio.id = :studioId")
    Optional<FavoriteEntity> findByIdAndStudioId(@Param("id") UUID id, @Param("studioId") UUID studioId);
}
