package org.example.showtimebackend.user.service;

import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.exception.DuplicateResourceException;
import org.example.showtimebackend.common.exception.ResourceNotFoundException;
import org.example.showtimebackend.studio.entity.StudioEntity;
import org.example.showtimebackend.studio.service.StudioService;
import org.example.showtimebackend.role.entity.RoleEntity;
import org.example.showtimebackend.role.service.RoleService;
import org.example.showtimebackend.user.dto.CreateUserRequest;
import org.example.showtimebackend.user.dto.UpdateUserRequest;
import org.example.showtimebackend.user.dto.UserResponse;
import org.example.showtimebackend.user.entity.UserEntity;
import org.example.showtimebackend.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final StudioService studioService;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper,
                       StudioService studioService, RoleService roleService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.studioService = studioService;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse create(UUID studioId, CreateUserRequest request) {
        if (userRepository.existsByEmailAndStudioId(request.email(), studioId)) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        StudioEntity studio = studioService.getEntityById(studioId);
        String encodedPassword = passwordEncoder.encode(request.password());

        UserEntity entity = new UserEntity(request.name(), request.email(), encodedPassword, studio);

        if (request.roleIds() != null && !request.roleIds().isEmpty()) {
            Set<RoleEntity> roles = roleService.getEntitiesByIdsAndStudio(request.roleIds(), studioId);
            entity.setRoles(roles);
        }

        UserEntity saved = userRepository.save(entity);
        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse getById(UUID studioId, UUID id) {
        UserEntity entity = userRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return userMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public UserResponse getByEmail(UUID studioId, String email) {
        UserEntity entity = userRepository.findByEmailAndStudioId(email, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return userMapper.toResponse(entity);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllByStudio(UUID studioId, Pageable pageable) {
        Page<UserEntity> page = userRepository.findByStudioId(studioId, pageable);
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
    public PageResponse<UserResponse> getActiveByStudio(UUID studioId, Pageable pageable) {
        Page<UserEntity> page = userRepository.findByStudioIdAndActiveTrue(studioId, pageable);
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

    public UserResponse update(UUID studioId, UUID id, UpdateUserRequest request) {
        UserEntity entity = userRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (request.name() != null) {
            entity.setName(request.name());
        }

        if (request.email() != null && !request.email().equals(entity.getEmail())) {
            if (userRepository.existsByEmailAndStudioId(request.email(), studioId)) {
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
            Set<RoleEntity> roles = roleService.getEntitiesByIdsAndStudio(request.roleIds(), studioId);
            entity.setRoles(roles);
        }

        UserEntity saved = userRepository.save(entity);
        return userMapper.toResponse(saved);
    }

    public void delete(UUID studioId, UUID id) {
        UserEntity entity = userRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        userRepository.delete(entity);
    }

    public void deactivate(UUID studioId, UUID id) {
        UserEntity entity = userRepository.findByIdAndStudioId(id, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        entity.setActive(false);
        userRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public UserEntity getEntityByEmailAndStudio(String email, UUID studioId) {
        return userRepository.findByEmailAndStudioIdWithRolesAndPermissions(email, studioId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    }

    @Transactional(readOnly = true)
    public UserEntity getEntityById(UUID id) {
        return userRepository.findByIdWithRolesAndPermissions(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
    }
}
