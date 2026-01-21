package org.example.showtimebackend.favorite.dto;

import org.example.showtimebackend.show.entity.ShowType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record FavoriteResponse(
        UUID id,
        UUID userId,
        UUID showId,
        String showTitle,
        ShowType showType,
        BigDecimal showAverageScore,
        UUID studioId,
        LocalDateTime createdAt
) {
}
