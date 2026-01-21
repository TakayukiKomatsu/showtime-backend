package org.example.fishingbackend.organization.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrganizationResponse(
        UUID id,
        String name,
        String slug,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
