package org.example.fishingbackend.auth.dto;

import java.util.UUID;

public record SignupResponse(
        UUID organizationId,
        String organizationName,
        String organizationSlug,
        UUID userId,
        String email,
        String name,
        String message
) {
}
