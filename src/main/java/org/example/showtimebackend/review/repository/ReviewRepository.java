package org.example.showtimebackend.review.repository;

import org.example.showtimebackend.review.entity.ReviewEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<ReviewEntity, UUID> {

    Page<ReviewEntity> findByShowId(UUID showId, Pageable pageable);

    Page<ReviewEntity> findByUserId(UUID userId, Pageable pageable);

    Optional<ReviewEntity> findByUserIdAndShowId(UUID userId, UUID showId);

    boolean existsByUserIdAndShowId(UUID userId, UUID showId);

    @Query("SELECT AVG(r.score) FROM ReviewEntity r WHERE r.show.id = :showId")
    BigDecimal calculateAverageScoreByShowId(@Param("showId") UUID showId);

    @Query("SELECT COUNT(r) FROM ReviewEntity r WHERE r.show.id = :showId")
    Integer countByShowId(@Param("showId") UUID showId);

    @Query("SELECT r FROM ReviewEntity r WHERE r.id = :id AND r.user.studio.id = :studioId")
    Optional<ReviewEntity> findByIdAndStudioId(@Param("id") UUID id, @Param("studioId") UUID studioId);
}
