package org.example.showtimebackend.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateReviewRequest(
        @NotNull(message = "Show ID is required")
        UUID showId,

        @NotNull(message = "Score is required")
        @Min(value = 1, message = "Score must be at least 1")
        @Max(value = 5, message = "Score cannot exceed 5")
        Integer score,

        @Size(max = 2000, message = "Comment cannot exceed 2000 characters")
        String comment
) {
}
