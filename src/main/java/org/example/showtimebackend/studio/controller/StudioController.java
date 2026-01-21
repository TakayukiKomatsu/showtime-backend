package org.example.showtimebackend.studio.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.showtimebackend.auth.security.UserPrincipal;
import org.example.showtimebackend.common.security.StudioAccessValidator;
import org.example.showtimebackend.studio.dto.StudioResponse;
import org.example.showtimebackend.studio.dto.UpdateStudioRequest;
import org.example.showtimebackend.studio.service.StudioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/studios")
@Tag(name = "Studios", description = "Studio management API")
public class StudioController {

    private final StudioService studioService;
    private final StudioAccessValidator studioAccessValidator;

    public StudioController(StudioService studioService, StudioAccessValidator studioAccessValidator) {
        this.studioService = studioService;
        this.studioAccessValidator = studioAccessValidator;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get studio by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Studio found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Studio not found")
    })
    @PreAuthorize("hasAuthority('STUDIO_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<StudioResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, id);
        StudioResponse response = studioService.getById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/slug/{slug}")
    @Operation(summary = "Get studio by slug", description = "Public endpoint for login form to resolve studio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Studio found"),
            @ApiResponse(responseCode = "404", description = "Studio not found")
    })
    public ResponseEntity<StudioResponse> getBySlug(
            @Parameter(description = "Studio slug") @PathVariable String slug) {
        StudioResponse response = studioService.getBySlug(slug);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update studio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Studio updated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Studio not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate name or slug")
    })
    @PreAuthorize("hasAuthority('STUDIO_ADMIN') or hasAuthority('STUDIO_UPDATE')")
    public ResponseEntity<StudioResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID id,
            @Valid @RequestBody UpdateStudioRequest request) {
        studioAccessValidator.validateStudioAccess(principal, id);
        StudioResponse response = studioService.update(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate studio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Studio deactivated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Studio not found")
    })
    @PreAuthorize("hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Void> deactivate(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, id);
        studioService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
