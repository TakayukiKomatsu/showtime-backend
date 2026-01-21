package org.example.fishingbackend.organization.service;

import org.example.fishingbackend.organization.dto.CreateOrganizationRequest;
import org.example.fishingbackend.organization.dto.OrganizationResponse;
import org.example.fishingbackend.organization.entity.OrganizationEntity;
import org.springframework.stereotype.Component;

@Component
public class OrganizationMapper {

    public OrganizationEntity toEntity(CreateOrganizationRequest request) {
        return new OrganizationEntity(request.name(), request.slug());
    }

    public OrganizationResponse toResponse(OrganizationEntity entity) {
        return new OrganizationResponse(
                entity.getId(),
                entity.getName(),
                entity.getSlug(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
