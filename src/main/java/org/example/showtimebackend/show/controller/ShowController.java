package org.example.showtimebackend.show.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.showtimebackend.auth.security.UserPrincipal;
import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.security.StudioAccessValidator;
import org.example.showtimebackend.show.dto.CreateShowRequest;
import org.example.showtimebackend.show.dto.MediaUploadResponse;
import org.example.showtimebackend.show.dto.ShowResponse;
import org.example.showtimebackend.show.dto.UpdateShowRequest;
import org.example.showtimebackend.show.entity.ShowType;
import org.example.showtimebackend.show.service.MediaService;
import org.example.showtimebackend.show.service.ShowService;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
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
@RequestMapping("/api/studios/{studioId}/shows")
@Tag(name = "Shows", description = "Show management API")
public class ShowController {

    private final ShowService showService;
    private final MediaService mediaService;
    private final StudioAccessValidator studioAccessValidator;

    public ShowController(ShowService showService, MediaService mediaService, StudioAccessValidator studioAccessValidator) {
        this.showService = showService;
        this.mediaService = mediaService;
        this.studioAccessValidator = studioAccessValidator;
    }

    @PostMapping
    @Operation(summary = "Create show", description = "Creates a new show in the studio catalog")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Show created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "409", description = "Show title already exists")
    })
    @PreAuthorize("hasAuthority('SHOW_CREATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<ShowResponse> create(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Valid @RequestBody CreateShowRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        ShowResponse response = showService.create(studioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get show by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Show found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Show not found")
    })
    @PreAuthorize("hasAuthority('SHOW_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<ShowResponse> getById(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Show UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        ShowResponse response = showService.getById(studioId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all shows", description = "Returns paginated list of shows in studio")
    @ApiResponse(responseCode = "200", description = "Shows retrieved")
    @PreAuthorize("hasAuthority('SHOW_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<PageResponse<ShowResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Filter by type") @RequestParam(required = false) ShowType type,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

        studioAccessValidator.validateStudioAccess(principal, studioId);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<ShowResponse> response;
        if (type != null) {
            response = showService.getByStudioAndType(studioId, type, pageable);
        } else {
            response = showService.getAllByStudio(studioId, pageable);
        }
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update show")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Show updated"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Show not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate title")
    })
    @PreAuthorize("hasAuthority('SHOW_UPDATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<ShowResponse> update(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Show UUID") @PathVariable UUID id,
            @Valid @RequestBody UpdateShowRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        ShowResponse response = showService.update(studioId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete show")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Show deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Show not found")
    })
    @PreAuthorize("hasAuthority('SHOW_DELETE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Show UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        showService.delete(studioId, id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Upload media files for a show.
     * Only admins can upload media files (SHOW_UPDATE or STUDIO_ADMIN permission required).
     *
     * @param principal The authenticated user
     * @param studioId  The studio UUID
     * @param id        The show UUID
     * @param files     The files to upload (PNG, JPEG, JPG only)
     * @return MediaUploadResponse with uploaded file paths
     */
    @PostMapping(value = "/{id}/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload media files", description = "Upload images for a show (PNG, JPEG, JPG only)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Files uploaded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid file type or size"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Show not found")
    })
    @PreAuthorize("hasAuthority('SHOW_UPDATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<MediaUploadResponse> uploadMedia(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Show UUID") @PathVariable UUID id,
            @RequestParam("files") List<MultipartFile> files) throws IOException {

        studioAccessValidator.validateStudioAccess(principal, studioId);

        // Save each file and collect paths
        List<String> uploadedPaths = new ArrayList<>();
        for (MultipartFile file : files) {
            String path = mediaService.saveFile(id, file);
            uploadedPaths.add(path);
        }

        // Update show with new media files
        List<String> allMediaFiles = showService.addMediaFiles(studioId, id, uploadedPaths);

        return ResponseEntity.ok(MediaUploadResponse.success(id, uploadedPaths, allMediaFiles));
    }

    /**
     * Get media files for a show.
     *
     * @param principal The authenticated user
     * @param studioId  The studio UUID
     * @param id        The show UUID
     * @return List of media file paths
     */
    @GetMapping("/{id}/media")
    @Operation(summary = "Get media files", description = "Get list of media files for a show")
    @ApiResponse(responseCode = "200", description = "Media files retrieved")
    @PreAuthorize("hasAuthority('SHOW_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<List<String>> getMediaFiles(
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Show UUID") @PathVariable UUID id) {

        studioAccessValidator.validateStudioAccess(principal, studioId);
        List<String> mediaFiles = showService.getMediaFiles(studioId, id);
        return ResponseEntity.ok(mediaFiles);
    }
}
