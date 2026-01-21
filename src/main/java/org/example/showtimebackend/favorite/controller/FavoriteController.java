package org.example.showtimebackend.favorite.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.showtimebackend.auth.security.UserPrincipal;
import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.security.StudioAccessValidator;
import org.example.showtimebackend.favorite.dto.CreateFavoriteRequest;
import org.example.showtimebackend.favorite.dto.FavoriteResponse;
import org.example.showtimebackend.favorite.service.FavoriteService;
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
@RequestMapping("/api/studios/{studioId}/favorites")
@Tag(name = "Favorites", description = "Favorites management API")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final StudioAccessValidator studioAccessValidator;

    public FavoriteController(FavoriteService favoriteService, StudioAccessValidator studioAccessValidator) {
        this.favoriteService = favoriteService;
        this.studioAccessValidator = studioAccessValidator;
    }

    @PostMapping
    @Operation(summary = "Add to favorites", description = "Adds a show to current user's favorites")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Added to favorites"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "409", description = "Show already in favorites")
    })
    @PreAuthorize("hasAuthority('FAVORITE_CREATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<FavoriteResponse> create(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateFavoriteRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        FavoriteResponse response = favoriteService.create(principal.getUserId(), studioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Get my favorites", description = "Returns paginated list of current user's favorites")
    @ApiResponse(responseCode = "200", description = "Favorites retrieved")
    @PreAuthorize("hasAuthority('FAVORITE_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<PageResponse<FavoriteResponse>> getMyFavorites(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

        studioAccessValidator.validateStudioAccess(principal, studioId);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<FavoriteResponse> response = favoriteService.getByUser(principal.getUserId(), pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/check/{showId}")
    @Operation(summary = "Check if favorited", description = "Checks if a show is in current user's favorites")
    @ApiResponse(responseCode = "200", description = "Check result returned")
    @PreAuthorize("hasAuthority('FAVORITE_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Boolean> isFavorited(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Show UUID") @PathVariable UUID showId,
            @AuthenticationPrincipal UserPrincipal principal) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        boolean result = favoriteService.isFavorited(principal.getUserId(), showId);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove from favorites by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Removed from favorites"),
            @ApiResponse(responseCode = "403", description = "Access denied or cannot remove other's favorite"),
            @ApiResponse(responseCode = "404", description = "Favorite not found")
    })
    @PreAuthorize("hasAuthority('FAVORITE_DELETE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Favorite UUID") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        favoriteService.delete(id, principal.getUserId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/show/{showId}")
    @Operation(summary = "Remove show from favorites")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Removed from favorites"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Favorite not found")
    })
    @PreAuthorize("hasAuthority('FAVORITE_DELETE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Void> deleteByShow(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Show UUID") @PathVariable UUID showId,
            @AuthenticationPrincipal UserPrincipal principal) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        favoriteService.deleteByShow(principal.getUserId(), showId);
        return ResponseEntity.noContent().build();
    }
}
