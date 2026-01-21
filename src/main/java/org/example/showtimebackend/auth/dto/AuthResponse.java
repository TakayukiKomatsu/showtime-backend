package org.example.showtimebackend.auth.dto;

import java.util.Set;
import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        UUID studioId,
        String email,
        String name,
        Set<String> roles,
        Set<String> permissions
) {
    public AuthResponse(String accessToken, String refreshToken, long expiresIn,
                        UUID userId, UUID studioId, String email, String name,
                        Set<String> roles, Set<String> permissions) {
        this(accessToken, refreshToken, "Bearer", expiresIn, userId, studioId, email, name, roles, permissions);
    }
}
