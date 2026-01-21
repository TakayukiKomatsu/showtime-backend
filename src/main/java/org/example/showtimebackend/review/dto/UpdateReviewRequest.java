package org.example.showtimebackend.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateReviewRequest(
        @Min(value = 1, message = "Score must be at least 1")
        @Max(value = 5, message = "Score cannot exceed 5")
        Integer score,

        @Size(max = 2000, message = "Comment cannot exceed 2000 characters")
        String comment
) {
}
