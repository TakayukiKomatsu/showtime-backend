package org.example.showtimebackend.role.dto;

import org.example.showtimebackend.permission.dto.PermissionResponse;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record RoleResponse(
        UUID id,
        String name,
        UUID studioId,
        Set<PermissionResponse> permissions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
