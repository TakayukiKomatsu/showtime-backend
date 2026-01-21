package org.example.showtimebackend.auth.dto;

import java.util.UUID;

public record SignupResponse(
        UUID studioId,
        String studioName,
        String studioSlug,
        UUID userId,
        String email,
        String name,
        String message
) {
}
