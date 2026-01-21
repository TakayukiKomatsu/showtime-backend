package org.example.showtimebackend.studio.service;

import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.exception.DuplicateResourceException;
import org.example.showtimebackend.common.exception.ResourceNotFoundException;
import org.example.showtimebackend.studio.dto.CreateStudioRequest;
import org.example.showtimebackend.studio.dto.StudioResponse;
import org.example.showtimebackend.studio.dto.UpdateStudioRequest;
import org.example.showtimebackend.studio.entity.StudioEntity;
import org.example.showtimebackend.studio.repository.StudioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class StudioService {

    private final StudioRepository studioRepository;
    private final StudioMapper studioMapper;

    public StudioService(StudioRepository studioRepository, StudioMapper studioMapper) {
        this.studioRepository = studioRepository;
        this.studioMapper = studioMapper;
    }

    public StudioResponse create(CreateStudioRequest request) {
        if (studioRepository.existsByName(request.name())) {
            throw new DuplicateResourceException("Studio", "name", request.name());
        }
        if (studioRepository.existsBySlug(request.slug())) {
            throw new DuplicateResourceException("Studio", "slug", request.slug());
        }

        StudioEntity entity = studioMapper.toEntity(request);
        StudioEntity saved = studioRepository.save(entity);
        return studioMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public StudioResponse getById(UUID id) {
        StudioEntity entity = studioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Studio", "id", id));
        return studioMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public StudioResponse getBySlug(String slug) {
        StudioEntity entity = studioRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Studio", "slug", slug));
        return studioMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<StudioResponse> getAll(Pageable pageable) {
        Page<StudioEntity> page = studioRepository.findAll(pageable);
        List<StudioResponse> content = page.getContent().stream()
                .map(studioMapper::toResponse)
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

    public StudioResponse update(UUID id, UpdateStudioRequest request) {
        StudioEntity entity = studioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Studio", "id", id));

        if (request.name() != null && !request.name().equals(entity.getName())) {
            if (studioRepository.existsByName(request.name())) {
                throw new DuplicateResourceException("Studio", "name", request.name());
            }
            entity.setName(request.name());
        }

        if (request.slug() != null && !request.slug().equals(entity.getSlug())) {
            if (studioRepository.existsBySlug(request.slug())) {
                throw new DuplicateResourceException("Studio", "slug", request.slug());
            }
            entity.setSlug(request.slug());
        }

        if (request.active() != null) {
            entity.setActive(request.active());
        }

        StudioEntity saved = studioRepository.save(entity);
        return studioMapper.toResponse(saved);
    }

    public void deactivate(UUID id) {
        StudioEntity entity = studioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Studio", "id", id));
        entity.setActive(false);
        studioRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public StudioEntity getEntityById(UUID id) {
        return studioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Studio", "id", id));
    }

    public StudioEntity save(StudioEntity studio) {
        return studioRepository.save(studio);
    }
}
