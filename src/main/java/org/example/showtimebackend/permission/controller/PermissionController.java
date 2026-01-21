package org.example.showtimebackend.permission.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.showtimebackend.permission.dto.PermissionResponse;
import org.example.showtimebackend.permission.service.PermissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/permissions")
@Tag(name = "Permissions", description = "Permission management API")
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @GetMapping
    @Operation(summary = "Get all permissions", description = "Returns list of all available permissions")
    @ApiResponse(responseCode = "200", description = "Permissions retrieved")
    @PreAuthorize("hasAuthority('ROLE_READ') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<List<PermissionResponse>> getAll() {
        List<PermissionResponse> permissions = permissionService.getAll();
        return ResponseEntity.ok(permissions);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get permission by ID")
    @ApiResponse(responseCode = "200", description = "Permission found")
    @PreAuthorize("hasAuthority('ROLE_READ') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<PermissionResponse> getById(
            @Parameter(description = "Permission UUID") @PathVariable UUID id) {
        PermissionResponse permission = permissionService.getById(id);
        return ResponseEntity.ok(permission);
    }
}
