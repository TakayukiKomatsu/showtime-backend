package org.example.showtimebackend.auth.service;

import org.example.showtimebackend.auth.dto.*;
import org.example.showtimebackend.auth.entity.RefreshTokenEntity;
import org.example.showtimebackend.auth.repository.RefreshTokenRepository;
import org.example.showtimebackend.auth.security.JwtService;
import org.example.showtimebackend.common.exception.DuplicateResourceException;
import org.example.showtimebackend.common.exception.ResourceNotFoundException;
import org.example.showtimebackend.common.exception.UnauthorizedException;
import org.example.showtimebackend.studio.dto.CreateStudioRequest;
import org.example.showtimebackend.studio.entity.StudioEntity;
import org.example.showtimebackend.studio.service.StudioService;
import org.example.showtimebackend.permission.entity.PermissionEntity;
import org.example.showtimebackend.permission.repository.PermissionRepository;
import org.example.showtimebackend.role.entity.RoleEntity;
import org.example.showtimebackend.role.repository.RoleRepository;
import org.example.showtimebackend.user.entity.UserEntity;
import org.example.showtimebackend.user.repository.UserRepository;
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

    private final UserRepository userRepository;
    private final StudioService studioService;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, StudioService studioService,
                       RoleRepository roleRepository, PermissionRepository permissionRepository,
                       RefreshTokenRepository refreshTokenRepository, JwtService jwtService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studioService = studioService;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public SignupResponse signup(SignupRequest request) {
        // Create studio
        CreateStudioRequest studioRequest = new CreateStudioRequest(
                request.studioName(),
                request.studioSlug()
        );
        var studioResponse = studioService.create(studioRequest);
        StudioEntity studio = studioService.getEntityById(studioResponse.id());

        // Check if email already exists in studio
        if (userRepository.existsByEmailAndStudioId(request.email(), studio.getId())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        // Create ADMIN role with all permissions for the studio
        Set<PermissionEntity> allPermissions = new HashSet<>(permissionRepository.findAll());
        RoleEntity adminRole = new RoleEntity("ADMIN", studio);
        adminRole.setPermissions(allPermissions);
        adminRole = roleRepository.save(adminRole);

        // Create USER role with basic permissions
        Set<PermissionEntity> userPermissions = permissionRepository.findByNameIn(
                Set.of("USER_READ", "STUDIO_READ", "SHOW_READ", "REVIEW_CREATE", "REVIEW_READ", "REVIEW_UPDATE",
                        "FAVORITE_CREATE", "FAVORITE_READ", "FAVORITE_DELETE")
        );
        RoleEntity userRole = new RoleEntity("USER", studio);
        userRole.setPermissions(userPermissions);
        roleRepository.save(userRole);

        // Create the admin user
        String encodedPassword = passwordEncoder.encode(request.password());
        UserEntity user = new UserEntity(request.name(), request.email(), encodedPassword, studio);
        user.addRole(adminRole);
        user = userRepository.save(user);

        // Set the admin user as the studio owner
        studio.setOwner(user);
        studioService.save(studio);

        return new SignupResponse(
                studio.getId(),
                studio.getName(),
                studio.getSlug(),
                user.getId(),
                user.getEmail(),
                user.getName(),
                "Studio and admin user created successfully"
        );
    }

    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmailAndStudioIdWithRolesAndPermissions(
                        request.email(), request.studioId())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!user.isActive()) {
            throw new UnauthorizedException("User account is deactivated");
        }

        if (!user.getStudio().isActive()) {
            throw new UnauthorizedException("Studio is deactivated");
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
                user.getStudio().getId(),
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
                user.getStudio().getId(),
                user.getEmail(),
                user.getName(),
                roles,
                permissions
        );
    }
}
