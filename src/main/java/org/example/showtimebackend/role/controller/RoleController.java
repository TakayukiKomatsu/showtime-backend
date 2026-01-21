package org.example.showtimebackend.role.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.showtimebackend.auth.security.UserPrincipal;
import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.security.StudioAccessValidator;
import org.example.showtimebackend.role.dto.CreateRoleRequest;
import org.example.showtimebackend.role.dto.RoleResponse;
import org.example.showtimebackend.role.dto.UpdateRoleRequest;
import org.example.showtimebackend.role.service.RoleService;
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
@RequestMapping("/api/studios/{studioId}/roles")
@Tag(name = "Roles", description = "Role management API")
public class RoleController {

    private final RoleService roleService;
    private final StudioAccessValidator studioAccessValidator;

    public RoleController(RoleService roleService, StudioAccessValidator studioAccessValidator) {
        this.roleService = roleService;
        this.studioAccessValidator = studioAccessValidator;
    }

    @PostMapping
    @Operation(summary = "Create role", description = "Creates a new role in the studio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Role created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "409", description = "Role already exists")
    })
    @PreAuthorize("hasAuthority('ROLE_CREATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<RoleResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Valid @RequestBody CreateRoleRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        RoleResponse response = roleService.create(studioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get role by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found")
    })
    @PreAuthorize("hasAuthority('ROLE_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<RoleResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Role UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        RoleResponse response = roleService.getById(studioId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all roles", description = "Returns paginated list of roles in studio")
    @ApiResponse(responseCode = "200", description = "Roles retrieved")
    @PreAuthorize("hasAuthority('ROLE_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<PageResponse<RoleResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "asc") String sortDir) {

        studioAccessValidator.validateStudioAccess(principal, studioId);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<RoleResponse> response = roleService.getAllByStudio(studioId, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role updated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate name")
    })
    @PreAuthorize("hasAuthority('ROLE_UPDATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<RoleResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Role UUID") @PathVariable UUID id,
            @Valid @RequestBody UpdateRoleRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        RoleResponse response = roleService.update(studioId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Role not found")
    })
    @PreAuthorize("hasAuthority('ROLE_DELETE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Role UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        roleService.delete(studioId, id);
        return ResponseEntity.noContent().build();
    }
}
