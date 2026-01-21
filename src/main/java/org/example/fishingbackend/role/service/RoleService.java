package org.example.fishingbackend.role.service;

import org.example.fishingbackend.common.dto.PageResponse;
import org.example.fishingbackend.common.exception.DuplicateResourceException;
import org.example.fishingbackend.common.exception.ResourceNotFoundException;
import org.example.fishingbackend.organization.entity.OrganizationEntity;
import org.example.fishingbackend.organization.service.OrganizationService;
import org.example.fishingbackend.permission.entity.PermissionEntity;
import org.example.fishingbackend.permission.repository.PermissionRepository;
import org.example.fishingbackend.role.dto.CreateRoleRequest;
import org.example.fishingbackend.role.dto.RoleResponse;
import org.example.fishingbackend.role.dto.UpdateRoleRequest;
import org.example.fishingbackend.role.entity.RoleEntity;
import org.example.fishingbackend.role.repository.RoleRepository;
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
    private final OrganizationService organizationService;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleRepository roleRepository, RoleMapper roleMapper,
                       OrganizationService organizationService, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
        this.organizationService = organizationService;
        this.permissionRepository = permissionRepository;
    }

    public RoleResponse create(UUID organizationId, CreateRoleRequest request) {
        if (roleRepository.existsByNameAndOrganizationId(request.name(), organizationId)) {
            throw new DuplicateResourceException("Role", "name", request.name());
        }

        OrganizationEntity organization = organizationService.getEntityById(organizationId);
        RoleEntity entity = new RoleEntity(request.name(), organization);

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
    public RoleResponse getById(UUID organizationId, UUID id) {
        RoleEntity entity = roleRepository.findByIdAndOrganizationId(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        return roleMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<RoleResponse> getAllByOrganization(UUID organizationId, Pageable pageable) {
        Page<RoleEntity> page = roleRepository.findByOrganizationId(organizationId, pageable);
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

    public RoleResponse update(UUID organizationId, UUID id, UpdateRoleRequest request) {
        RoleEntity entity = roleRepository.findByIdAndOrganizationId(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));

        if (request.name() != null && !request.name().equals(entity.getName())) {
            if (roleRepository.existsByNameAndOrganizationId(request.name(), organizationId)) {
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

    public void delete(UUID organizationId, UUID id) {
        RoleEntity entity = roleRepository.findByIdAndOrganizationId(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        roleRepository.delete(entity);
    }

    @Transactional(readOnly = true)
    public Set<RoleEntity> getEntitiesByIdsAndOrganization(Set<UUID> ids, UUID organizationId) {
        return roleRepository.findByIdInAndOrganizationIdWithPermissions(ids, organizationId);
    }

    @Transactional(readOnly = true)
    public RoleEntity getEntityByNameAndOrganization(String name, UUID organizationId) {
        return roleRepository.findByNameAndOrganizationId(name, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", name));
    }
}
