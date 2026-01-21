package org.example.showtimebackend.review.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.showtimebackend.auth.security.UserPrincipal;
import org.example.showtimebackend.common.dto.PageResponse;
import org.example.showtimebackend.common.security.StudioAccessValidator;
import org.example.showtimebackend.review.dto.CreateReviewRequest;
import org.example.showtimebackend.review.dto.ReviewResponse;
import org.example.showtimebackend.review.dto.UpdateReviewRequest;
import org.example.showtimebackend.review.service.ReviewService;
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
@RequestMapping("/api/studios/{studioId}/reviews")
@Tag(name = "Reviews", description = "Review management API")
public class ReviewController {

    private final ReviewService reviewService;
    private final StudioAccessValidator studioAccessValidator;

    public ReviewController(ReviewService reviewService, StudioAccessValidator studioAccessValidator) {
        this.reviewService = reviewService;
        this.studioAccessValidator = studioAccessValidator;
    }

    @PostMapping
    @Operation(summary = "Create review", description = "Creates a new review for a show")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Review created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "409", description = "User already reviewed this show")
    })
    @PreAuthorize("hasAuthority('REVIEW_CREATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<ReviewResponse> create(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody CreateReviewRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        ReviewResponse response = reviewService.create(principal.getUserId(), studioId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get review by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Review found"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @PreAuthorize("hasAuthority('REVIEW_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<ReviewResponse> getById(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Review UUID") @PathVariable UUID id) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        ReviewResponse response = reviewService.getById(id, studioId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/show/{showId}")
    @Operation(summary = "Get reviews by show", description = "Returns paginated list of reviews for a show")
    @ApiResponse(responseCode = "200", description = "Reviews retrieved")
    @PreAuthorize("hasAuthority('REVIEW_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<PageResponse<ReviewResponse>> getByShow(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @AuthenticationPrincipal UserPrincipal principal,
            @Parameter(description = "Show UUID") @PathVariable UUID showId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

        studioAccessValidator.validateStudioAccess(principal, studioId);

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<ReviewResponse> response = reviewService.getByShow(showId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    @Operation(summary = "Get my reviews", description = "Returns paginated list of current user's reviews")
    @ApiResponse(responseCode = "200", description = "Reviews retrieved")
    @PreAuthorize("hasAuthority('REVIEW_READ') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<PageResponse<ReviewResponse>> getMyReviews(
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

        PageResponse<ReviewResponse> response = reviewService.getByUser(principal.getUserId(), pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update review", description = "Updates the current user's review")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Review updated"),
            @ApiResponse(responseCode = "403", description = "Access denied or cannot update other's review"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @PreAuthorize("hasAuthority('REVIEW_UPDATE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<ReviewResponse> update(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Review UUID") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody UpdateReviewRequest request) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        ReviewResponse response = reviewService.update(id, principal.getUserId(), request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete review", description = "Deletes the current user's review or any review if admin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Review deleted"),
            @ApiResponse(responseCode = "403", description = "Access denied or cannot delete other's review"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @PreAuthorize("hasAuthority('REVIEW_DELETE') or hasAuthority('STUDIO_ADMIN')")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Studio UUID") @PathVariable UUID studioId,
            @Parameter(description = "Review UUID") @PathVariable UUID id,
            @AuthenticationPrincipal UserPrincipal principal) {
        studioAccessValidator.validateStudioAccess(principal, studioId);
        boolean isAdmin = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("STUDIO_ADMIN") || a.getAuthority().equals("REVIEW_DELETE"));
        reviewService.delete(id, principal.getUserId(), isAdmin);
        return ResponseEntity.noContent().build();
    }
}
