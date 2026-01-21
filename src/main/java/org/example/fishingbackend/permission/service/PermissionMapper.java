package org.example.fishingbackend.permission.service;

import org.example.fishingbackend.permission.dto.PermissionResponse;
import org.example.fishingbackend.permission.entity.PermissionEntity;
import org.springframework.stereotype.Component;

@Component
public class PermissionMapper {

    public PermissionResponse toResponse(PermissionEntity entity) {
        return new PermissionResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCreatedAt()
        );
    }
}
