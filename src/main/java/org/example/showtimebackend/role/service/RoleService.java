package org.example.showtimebackend.role.service;

import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.exception.DuplicateResourceException;
import org.example.showtimebackend.common.exception.ResourceNotFoundException;
import org.example.showtimebackend.studio.entity.StudioEntity;
import org.example.showtimebackend.studio.service.StudioService;
import org.example.showtimebackend.permission.entity.PermissionEntity;
import org.example.showtimebackend.permission.repository.PermissionRepository;
import org.example.showtimebackend.role.dto.CreateRoleRequest;
import org.example.showtimebackend.role.dto.RoleResponse;
import org.example.showtimebackend.role.dto.UpdateRoleRequest;
import org.example.showtimebackend.role.entity.RoleEntity;
import org.example.showtimebackend.role.repository.RoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    private final StudioService studioService;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, RoleMapper roleMapper,
                       StudioService studioService, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
        this.studioService = studioService;
        this.permissionRepository = permissionRepository;
    }

    public RoleResponse create(UUID studioId, CreateRoleRequest request) {
        if (roleRepository.existsByNameAndStudioId(request.name(), studioId)) {
            throw new DuplicateResourceException("Role", "name", request.name());
        }

        StudioEntity studio = studioService.getEntityById(studioId);
        RoleEntity entity = new RoleEntity(request.name(), studio);

        if (request.permissionIds() != null && !request.permissionIds().isEmpty()) {
            Set<PermissionEntity> permissions = new HashSet<>(
                    permissionRepository.findAllById(request.permissionIds())
            );
            entity.setPermissions(permissions);
        }

        RoleEntity saved = roleRepository.save(entity);
        return roleMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public RoleResponse getById(UUID studioId, UUID id) {
        RoleEntity entity = roleRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        return roleMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<RoleResponse> getAllByStudio(UUID studioId, Pageable pageable) {
        Page<RoleEntity> page = roleRepository.findByStudioId(studioId, pageable);
        List<RoleResponse> content = page.getContent().stream()
                .map(roleMapper::toResponse)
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

    public RoleResponse update(UUID studioId, UUID id, UpdateRoleRequest request) {
        RoleEntity entity = roleRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

        if (request.name() != null && !request.name().equals(entity.getName())) {
            if (roleRepository.existsByNameAndStudioId(request.name(), studioId)) {
                throw new DuplicateResourceException("Role", "name", request.name());
            }
            entity.setName(request.name());
        }

        if (request.permissionIds() != null) {
            Set<PermissionEntity> permissions = new HashSet<>(
                    permissionRepository.findAllById(request.permissionIds())
            );
            entity.setPermissions(permissions);
        }

        RoleEntity saved = roleRepository.save(entity);
        return roleMapper.toResponse(saved);
    }

    public void delete(UUID studioId, UUID id) {
        RoleEntity entity = roleRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        roleRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public Set<RoleEntity> getEntitiesByIdsAndStudio(Set<UUID> ids, UUID studioId) {
        return roleRepository.findByIdInAndStudioIdWithPermissions(ids, studioId);
    }

    @Transactional(readOnly = true)
    public RoleEntity getEntityByNameAndStudio(String name, UUID studioId) {
        return roleRepository.findByNameAndStudioId(name, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", name));
    }
}
