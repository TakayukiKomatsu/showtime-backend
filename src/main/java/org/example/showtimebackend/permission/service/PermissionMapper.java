package org.example.showtimebackend.permission.service;

import org.example.showtimebackend.permission.dto.PermissionResponse;
import org.example.showtimebackend.permission.entity.PermissionEntity;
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
