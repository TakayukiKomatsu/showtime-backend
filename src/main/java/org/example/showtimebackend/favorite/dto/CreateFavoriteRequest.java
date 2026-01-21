package org.example.showtimebackend.favorite.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateFavoriteRequest(
        @NotNull(message = "Show ID is required")
        UUID showId
) {
}
