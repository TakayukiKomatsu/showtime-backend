package org.example.showtimebackend.show.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.example.showtimebackend.show.entity.ShowType;

public record UpdateShowRequest(
        @Size(min = 1, max = 255, message = "Title must be between 1 and 255 characters")
        String title,

        @Size(max = 5000, message = "Description cannot exceed 5000 characters")
        String description,

        ShowType type,

        @Min(value = 1800, message = "Release year must be at least 1800")
        @Max(value = 2100, message = "Release year cannot exceed 2100")
        Integer releaseYear
) {
}
