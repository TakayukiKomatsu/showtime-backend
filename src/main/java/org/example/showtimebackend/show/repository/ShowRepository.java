package org.example.showtimebackend.show.repository;

import org.example.showtimebackend.show.entity.ShowEntity;
import org.example.showtimebackend.show.entity.ShowType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShowRepository extends JpaRepository<ShowEntity, UUID> {

    Page<ShowEntity> findByStudioId(UUID studioId, Pageable pageable);

    Page<ShowEntity> findByStudioIdAndType(UUID studioId, ShowType type, Pageable pageable);

    Optional<ShowEntity> findByIdAndStudioId(UUID id, UUID studioId);

    boolean existsByTitleAndStudioId(String title, UUID studioId);

    @Modifying
    @Query("UPDATE ShowEntity s SET s.averageScore = :avgScore, s.totalReviews = :totalReviews WHERE s.id = :showId")
    void updateShowMetrics(@Param("showId") UUID showId, @Param("avgScore") BigDecimal avgScore, @Param("totalReviews") Integer totalReviews);
}
