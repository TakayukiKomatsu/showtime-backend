package org.example.fishingbackend.auth.service;

import org.example.fishingbackend.auth.dto.*;
import org.example.fishingbackend.auth.entity.RefreshTokenEntity;
import org.example.fishingbackend.auth.repository.RefreshTokenRepository;
import org.example.fishingbackend.auth.security.JwtService;
import org.example.fishingbackend.common.exception.DuplicateResourceException;
import org.example.fishingbackend.common.exception.ResourceNotFoundException;
import org.example.fishingbackend.common.exception.UnauthorizedException;
import org.example.fishingbackend.organization.dto.CreateOrganizationRequest;
import org.example.fishingbackend.organization.entity.OrganizationEntity;
import org.example.fishingbackend.organization.service.OrganizationService;
import org.example.fishingbackend.permission.entity.PermissionEntity;
import org.example.fishingbackend.permission.repository.PermissionRepository;
import org.example.fishingbackend.role.entity.RoleEntity;
import org.example.fishingbackend.role.repository.RoleRepository;
import org.example.fishingbackend.user.entity.UserEntity;
import org.example.fishingbackend.user.repository.UserRepository;
import org.example.fishingbackend.user.service.UserService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final OrganizationService organizationService;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserService userService, UserRepository userRepository,
                       OrganizationService organizationService, RoleRepository roleRepository,
                       PermissionRepository permissionRepository, RefreshTokenRepository refreshTokenRepository,
                       JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.organizationService = organizationService;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public SignupResponse signup(SignupRequest request) {
        // Create organization
        CreateOrganizationRequest orgRequest = new CreateOrganizationRequest(
                request.organizationName(),
                request.organizationSlug()
        );
        var orgResponse = organizationService.create(orgRequest);
        OrganizationEntity organization = organizationService.getEntityById(orgResponse.id());

        // Check if email already exists in organization
        if (userRepository.existsByEmailAndOrganizationId(request.email(), organization.getId())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        // Create ADMIN role with all permissions for the organization
        Set<PermissionEntity> allPermissions = new HashSet<>(permissionRepository.findAll());
        RoleEntity adminRole = new RoleEntity("ADMIN", organization);
        adminRole.setPermissions(allPermissions);
        adminRole = roleRepository.save(adminRole);

        // Create USER role with basic permissions
        Set<PermissionEntity> userPermissions = permissionRepository.findByNameIn(
                Set.of("USER_READ", "ORG_READ")
        );
        RoleEntity userRole = new RoleEntity("USER", organization);
        userRole.setPermissions(userPermissions);
        roleRepository.save(userRole);

        // Create the admin user
        String encodedPassword = passwordEncoder.encode(request.password());
        UserEntity user = new UserEntity(request.name(), request.email(), encodedPassword, organization);
        user.addRole(adminRole);
        user = userRepository.save(user);

        return new SignupResponse(
                organization.getId(),
                organization.getName(),
                organization.getSlug(),
                user.getId(),
                user.getEmail(),
                user.getName(),
                "Organization and admin user created successfully"
        );
    }

    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmailAndOrganizationIdWithRolesAndPermissions(
                        request.email(), request.organizationId())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!user.isActive()) {
            throw new UnauthorizedException("User account is deactivated");
        }

        if (!user.getOrganization().isActive()) {
            throw new UnauthorizedException("Organization is deactivated");
        }

        return generateAuthResponse(user);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshTokenEntity refreshToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!refreshToken.isValid()) {
            throw new UnauthorizedException("Refresh token is expired or revoked");
        }

        // Revoke old refresh token
        refreshToken.setRevoked(true);
        refreshTokenRepository.save(refreshToken);

        // Get user with roles and permissions
        UserEntity user = userRepository.findByIdWithRolesAndPermissions(refreshToken.getUser().getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", refreshToken.getUser().getId()));

        return generateAuthResponse(user);
    }

    public void logout(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }

    private AuthResponse generateAuthResponse(UserEntity user) {
        Set<String> roles = user.getRoles().stream()
                .map(RoleEntity::getName)
                .collect(Collectors.toSet());

        Set<String> permissions = user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionEntity::getName)
                .collect(Collectors.toSet());

        String accessToken = jwtService.generateAccessToken(
                user.getId(),
                user.getOrganization().getId(),
                user.getEmail(),
                roles,
                permissions
        );

        String refreshToken = jwtService.generateRefreshToken(user.getId(), user.getEmail());

        // Save refresh token
        LocalDateTime expiresAt = LocalDateTime.now()
                .plusSeconds(jwtService.getRefreshExpiration() / 1000);
        RefreshTokenEntity refreshTokenEntity = new RefreshTokenEntity(refreshToken, user, expiresAt);
        refreshTokenRepository.save(refreshTokenEntity);

        return new AuthResponse(
                accessToken,
                refreshToken,
                jwtService.getJwtExpiration() / 1000,
                user.getId(),
                user.getOrganization().getId(),
                user.getEmail(),
                user.getName(),
                roles,
                permissions
        );
    }
}
