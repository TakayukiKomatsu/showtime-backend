package org.example.fishingbackend.user.service;

import org.example.fishingbackend.common.dto.PageResponse;
import org.example.fishingbackend.common.exception.DuplicateResourceException;
import org.example.fishingbackend.common.exception.ResourceNotFoundException;
import org.example.fishingbackend.organization.entity.OrganizationEntity;
import org.example.fishingbackend.organization.service.OrganizationService;
import org.example.fishingbackend.role.entity.RoleEntity;
import org.example.fishingbackend.role.service.RoleService;
import org.example.fishingbackend.user.dto.CreateUserRequest;
import org.example.fishingbackend.user.dto.UpdateUserRequest;
import org.example.fishingbackend.user.dto.UserResponse;
import org.example.fishingbackend.user.entity.UserEntity;
import org.example.fishingbackend.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final OrganizationService organizationService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper,
                       OrganizationService organizationService, RoleService roleService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.organizationService = organizationService;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse create(UUID organizationId, CreateUserRequest request) {
        if (userRepository.existsByEmailAndOrganizationId(request.email(), organizationId)) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        OrganizationEntity organization = organizationService.getEntityById(organizationId);
        String encodedPassword = passwordEncoder.encode(request.password());

        UserEntity entity = new UserEntity(request.name(), request.email(), encodedPassword, organization);

        if (request.roleIds() != null && !request.roleIds().isEmpty()) {
            Set<RoleEntity> roles = roleService.getEntitiesByIdsAndOrganization(request.roleIds(), organizationId);
            entity.setRoles(roles);
        }

        UserEntity saved = userRepository.save(entity);
        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID organizationId, UUID id) {
        UserEntity entity = userRepository.findByIdAndOrganizationId(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return userMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public UserResponse getByEmail(UUID organizationId, String email) {
        UserEntity entity = userRepository.findByEmailAndOrganizationId(email, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllByOrganization(UUID organizationId, Pageable pageable) {
        Page<UserEntity> page = userRepository.findByOrganizationId(organizationId, pageable);
        List<UserResponse> content = page.getContent().stream()
                .map(userMapper::toResponse)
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

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getActiveByOrganization(UUID organizationId, Pageable pageable) {
        Page<UserEntity> page = userRepository.findByOrganizationIdAndActiveTrue(organizationId, pageable);
        List<UserResponse> content = page.getContent().stream()
                .map(userMapper::toResponse)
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

    public UserResponse update(UUID organizationId, UUID id, UpdateUserRequest request) {
        UserEntity entity = userRepository.findByIdAndOrganizationId(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (request.name() != null) {
            entity.setName(request.name());
        }

        if (request.email() != null && !request.email().equals(entity.getEmail())) {
            if (userRepository.existsByEmailAndOrganizationId(request.email(), organizationId)) {
                throw new DuplicateResourceException("User", "email", request.email());
            }
            entity.setEmail(request.email());
        }

        if (request.password() != null) {
            entity.setPassword(passwordEncoder.encode(request.password()));
        }

        if (request.active() != null) {
            entity.setActive(request.active());
        }

        if (request.roleIds() != null) {
            Set<RoleEntity> roles = roleService.getEntitiesByIdsAndOrganization(request.roleIds(), organizationId);
            entity.setRoles(roles);
        }

        UserEntity saved = userRepository.save(entity);
        return userMapper.toResponse(saved);
    }

    public void delete(UUID organizationId, UUID id) {
        UserEntity entity = userRepository.findByIdAndOrganizationId(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        userRepository.delete(entity);
    }

    public void deactivate(UUID organizationId, UUID id) {
        UserEntity entity = userRepository.findByIdAndOrganizationId(id, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        entity.setActive(false);
        userRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public UserEntity getEntityByEmailAndOrganization(String email, UUID organizationId) {
        return userRepository.findByEmailAndOrganizationIdWithRolesAndPermissions(email, organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @Transactional(readOnly = true)
    public UserEntity getEntityById(UUID id) {
        return userRepository.findByIdWithRolesAndPermissions(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }
}
