package org.example.showtimebackend.permission.service;

import org.example.showtimebackend.common.exception.ResourceNotFoundException;
import org.example.showtimebackend.permission.dto.PermissionResponse;
import org.example.showtimebackend.permission.entity.PermissionEntity;
import org.example.showtimebackend.permission.repository.PermissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    public PermissionService(PermissionRepository permissionRepository, PermissionMapper permissionMapper) {
        this.permissionRepository = permissionRepository;
        this.permissionMapper = permissionMapper;
    }

    public List<PermissionResponse> getAll() {
        return permissionRepository.findAll().stream()
                .map(permissionMapper::toResponse)
                .toList();
    }

    public PermissionResponse getById(UUID id) {
        PermissionEntity entity = permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission", "id", id));
        return permissionMapper.toResponse(entity);
    }

    public PermissionResponse getByName(String name) {
        PermissionEntity entity = permissionRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Permission", "name", name));
        return permissionMapper.toResponse(entity);
    }

    public Set<PermissionEntity> getEntitiesByNames(Set<String> names) {
        return permissionRepository.findByNameIn(names);
    }

    public PermissionEntity getEntityById(UUID id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission", "id", id));
    }
}
