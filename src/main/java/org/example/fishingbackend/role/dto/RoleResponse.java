package org.example.fishingbackend.role.dto;

import org.example.fishingbackend.permission.dto.PermissionResponse;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public record RoleResponse(
        UUID id,
        String name,
        UUID organizationId,
        Set<PermissionResponse> permissions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
