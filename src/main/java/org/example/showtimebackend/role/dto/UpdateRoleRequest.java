package org.example.showtimebackend.role.dto;

import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

public record UpdateRoleRequest(
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        String name,

        Set<UUID> permissionIds
) {
}
