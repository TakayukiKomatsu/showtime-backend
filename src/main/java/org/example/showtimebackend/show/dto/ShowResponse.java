package org.example.showtimebackend.show.dto;

import org.example.showtimebackend.show.entity.ShowType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ShowResponse(
        UUID id,
        UUID studioId,
        String title,
        String description,
        ShowType type,
        Integer releaseYear,
        BigDecimal averageScore,
        Integer totalReviews,
        List<String> mediaFiles,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
