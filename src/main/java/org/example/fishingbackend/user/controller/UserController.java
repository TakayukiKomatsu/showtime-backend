package org.example.fishingbackend.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.example.fishingbackend.common.dto.PageResponse;
import org.example.fishingbackend.user.dto.CreateUserRequest;
import org.example.fishingbackend.user.dto.UpdateUserRequest;
import org.example.fishingbackend.user.dto.UserResponse;
import org.example.fishingbackend.user.service.UserService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/organizations/{organizationId}/users")
@Tag(name = "Users", description = "User management API")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @Operation(summary = "Create user", description = "Creates a new user in the organization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    @PreAuthorize("hasAuthority('USER_CREATE') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<UserResponse> create(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Valid @RequestBody CreateUserRequest request) {
        UserResponse response = userService.create(organizationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_READ') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<UserResponse> getById(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "User UUID") @PathVariable UUID id) {
        UserResponse response = userService.getById(organizationId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Get user by email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_READ') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<UserResponse> getByEmail(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "User email") @PathVariable String email) {
        UserResponse response = userService.getByEmail(organizationId, email);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all users", description = "Returns paginated list of users in organization")
    @ApiResponse(responseCode = "200", description = "Users retrieved")
    @PreAuthorize("hasAuthority('USER_READ') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<PageResponse<UserResponse>> getAll(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<UserResponse> response = userService.getAllByOrganization(organizationId, pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/active")
    @Operation(summary = "Get active users", description = "Returns paginated list of active users")
    @ApiResponse(responseCode = "200", description = "Active users retrieved")
    @PreAuthorize("hasAuthority('USER_READ') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<PageResponse<UserResponse>> getActive(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "Page number") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PageResponse<UserResponse> response = userService.getActiveByOrganization(organizationId, pageable);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User updated"),
            @ApiResponse(responseCode = "404", description = "User not found"),
            @ApiResponse(responseCode = "409", description = "Duplicate email")
    })
    @PreAuthorize("hasAuthority('USER_UPDATE') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<UserResponse> update(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "User UUID") @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        UserResponse response = userService.update(organizationId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deleted"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_DELETE') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<Void> delete(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "User UUID") @PathVariable UUID id) {
        userService.delete(organizationId, id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "User deactivated"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @PreAuthorize("hasAuthority('USER_UPDATE') or hasAuthority('ORG_ADMIN')")
    public ResponseEntity<Void> deactivate(
            @Parameter(description = "Organization UUID") @PathVariable UUID organizationId,
            @Parameter(description = "User UUID") @PathVariable UUID id) {
        userService.deactivate(organizationId, id);
        return ResponseEntity.noContent().build();
    }
}
