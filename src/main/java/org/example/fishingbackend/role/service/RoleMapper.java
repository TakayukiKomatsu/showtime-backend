package org.example.fishingbackend.role.service;

import org.example.fishingbackend.permission.dto.PermissionResponse;
import org.example.fishingbackend.permission.service.PermissionMapper;
import org.example.fishingbackend.role.dto.RoleResponse;
import org.example.fishingbackend.role.entity.RoleEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class RoleMapper {

    private final PermissionMapper permissionMapper;

    public RoleMapper(PermissionMapper permissionMapper) {
        this.permissionMapper = permissionMapper;
    }

    public RoleResponse toResponse(RoleEntity entity) {
        Set<PermissionResponse> permissions = entity.getPermissions().stream()
                .map(permissionMapper::toResponse)
                .collect(Collectors.toSet());

        return new RoleResponse(
                entity.getId(),
                entity.getName(),
                entity.getOrganization().getId(),
                permissions,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
