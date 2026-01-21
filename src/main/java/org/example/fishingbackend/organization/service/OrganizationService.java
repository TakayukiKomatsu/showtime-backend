package org.example.fishingbackend.organization.service;

import org.example.fishingbackend.common.dto.PageResponse;
import org.example.fishingbackend.common.exception.DuplicateResourceException;
import org.example.fishingbackend.common.exception.ResourceNotFoundException;
import org.example.fishingbackend.organization.dto.CreateOrganizationRequest;
import org.example.fishingbackend.organization.dto.OrganizationResponse;
import org.example.fishingbackend.organization.dto.UpdateOrganizationRequest;
import org.example.fishingbackend.organization.entity.OrganizationEntity;
import org.example.fishingbackend.organization.repository.OrganizationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMapper organizationMapper;

    public OrganizationService(OrganizationRepository organizationRepository, OrganizationMapper organizationMapper) {
        this.organizationRepository = organizationRepository;
        this.organizationMapper = organizationMapper;
    }

    public OrganizationResponse create(CreateOrganizationRequest request) {
        if (organizationRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Organization", "name", request.name());
        }
        if (organizationRepository.existsBySlug(request.slug())) {
            throw new DuplicateResourceException("Organization", "slug", request.slug());
        }

        OrganizationEntity entity = organizationMapper.toEntity(request);
        OrganizationEntity saved = organizationRepository.save(entity);
        return organizationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getById(UUID id) {
        OrganizationEntity entity = organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", id));
        return organizationMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public OrganizationResponse getBySlug(String slug) {
        OrganizationEntity entity = organizationRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "slug", slug));
        return organizationMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrganizationResponse> getAll(Pageable pageable) {
        Page<OrganizationEntity> page = organizationRepository.findAll(pageable);
        List<OrganizationResponse> content = page.getContent().stream()
                .map(organizationMapper::toResponse)
                .toList();

        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    public OrganizationResponse update(UUID id, UpdateOrganizationRequest request) {
        OrganizationEntity entity = organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", id));

        if (request.name() != null && !request.name().equals(entity.getName())) {
            if (organizationRepository.existsByName(request.name())) {
                throw new DuplicateResourceException("Organization", "name", request.name());
            }
            entity.setName(request.name());
        }

        if (request.slug() != null && !request.slug().equals(entity.getSlug())) {
            if (organizationRepository.existsBySlug(request.slug())) {
                throw new DuplicateResourceException("Organization", "slug", request.slug());
            }
            entity.setSlug(request.slug());
        }

        if (request.active() != null) {
            entity.setActive(request.active());
        }

        OrganizationEntity saved = organizationRepository.save(entity);
        return organizationMapper.toResponse(saved);
    }

    public void delete(UUID id) {
        if (!organizationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Organization", "id", id);
        }
        organizationRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public OrganizationEntity getEntityById(UUID id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "id", id));
    }
}
