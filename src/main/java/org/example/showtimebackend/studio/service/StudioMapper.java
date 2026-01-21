package org.example.showtimebackend.studio.service;

import org.example.showtimebackend.studio.dto.CreateStudioRequest;
import org.example.showtimebackend.studio.dto.StudioResponse;
import org.example.showtimebackend.studio.entity.StudioEntity;
import org.springframework.stereotype.Component;

@Component
public class StudioMapper {

    public StudioEntity toEntity(CreateStudioRequest request) {
        return new StudioEntity(request.name(), request.slug());
    }

    public StudioResponse toResponse(StudioEntity entity) {
        return new StudioResponse(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.getOwner() != null ? entity.getOwner().getId() : null,
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
