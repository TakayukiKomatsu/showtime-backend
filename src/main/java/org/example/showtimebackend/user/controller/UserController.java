package org.example.showtimebackend.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.showtimebackend.auth.security.UserPrincipal;
import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.security.StudioAccessValidator;
import org.example.showtimebackend.user.dto.CreateUserRequest;
import org.example.showtimebackend.user.dto.UpdateUserRequest;
import org.example.showtimebackend.user.dto.UserResponse;
import org.example.showtimebackend.user.service.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/studios/{studioId}/users")
@Tag(name = "Users", description = "User management API")
public class UserController {

    private final UserService userService;
    private final StudioAccessValidator studioAccessValidator;

    public UserController(UserService userService, StudioAccessValidator studioAccessValidator) {
        this.userService = userService;
        this.studioAccessValidator = studioAccessValidator;
    }

    @PostMapping
    @Operation(summary = "Create user", description = "Creates a new user in the studio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PreAuthorize("hasAuthority('USER_CREATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<UserResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Valid @RequestBody CreateUserRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        UserResponse response = userService.create(studioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<UserResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "User UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        UserResponse response = userService.getById(studioId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user by email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<UserResponse> getByEmail(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "User email") @PathVariable String email) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        UserResponse response = userService.getByEmail(studioId, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all users", description = "Returns paginated list of users in studio")
    @ApiResponse(responseCode = "200", description = "Users retrieved")
    @PreAuthorize("hasAuthority('USER_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<PageResponse<UserResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

        studioAccessValidator.validateStudioAccess(principal, studioId);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<UserResponse> response = userService.getAllByStudio(studioId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @Operation(summary = "Get active users", description = "Returns paginated list of active users")
    @ApiResponse(responseCode = "200", description = "Active users retrieved")
    @PreAuthorize("hasAuthority('USER_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<PageResponse<UserResponse>> getActive(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

        studioAccessValidator.validateStudioAccess(principal, studioId);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<UserResponse> response = userService.getActiveByStudio(studioId, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate email")
    })
    @PreAuthorize("hasAuthority('USER_UPDATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<UserResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "User UUID") @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        UserResponse response = userService.update(studioId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_DELETE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "User UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        userService.delete(studioId, id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deactivated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_UPDATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Void> deactivate(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "User UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        userService.deactivate(studioId, id);
        return ResponseEntity.noContent().build();
    }
}
