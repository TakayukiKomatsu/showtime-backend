package org.example.showtimebackend.studio.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record StudioResponse(
        UUID id,
        String name,
        String slug,
        UUID ownerId,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
