package org.example.fishingbackend.role.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.fishingbackend.common.dto.PageResponse;
import org.example.fishingbackend.role.dto.CreateRoleRequest;
import org.example.fishingbackend.role.dto.RoleResponse;
import org.example.fishingbackend.role.dto.UpdateRoleRequest;
import org.example.fishingbackend.role.service.RoleService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/organizations/{organizationId}/roles")
@Tag(name = "Roles", description = "Role management API")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping
    @Operation(summary = "Create role", description = "Creates a new role in the organization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Role created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "409", description = "Role already exists")
    })
    @PreAuthorize("hasAuthority('ROLE_CREATE') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<RoleResponse> create(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Valid @RequestBody CreateRoleRequest request) {
        RoleResponse response = roleService.create(organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get role by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role found"),
            @ApiResponse(responseCode = "404", description = "Role not found")
    })
    @PreAuthorize("hasAuthority('ROLE_READ') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<RoleResponse> getById(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "Role UUID") @PathVariable UUID id) {
        RoleResponse response = roleService.getById(organizationId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all roles", description = "Returns paginated list of roles in organization")
    @ApiResponse(responseCode = "200", description = "Roles retrieved")
    @PreAuthorize("hasAuthority('ROLE_READ') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<PageResponse<RoleResponse>> getAll(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<RoleResponse> response = roleService.getAllByOrganization(organizationId, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role updated"),
            @ApiResponse(responseCode = "404", description = "Role not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate name")
    })
    @PreAuthorize("hasAuthority('ROLE_UPDATE') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<RoleResponse> update(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "Role UUID") @PathVariable UUID id,
            @Valid @RequestBody UpdateRoleRequest request) {
        RoleResponse response = roleService.update(organizationId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Role deleted"),
            @ApiResponse(responseCode = "404", description = "Role not found")
    })
    @PreAuthorize("hasAuthority('ROLE_DELETE') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "Role UUID") @PathVariable UUID id) {
        roleService.delete(organizationId, id);
        return ResponseEntity.noContent().build();
    }
}
