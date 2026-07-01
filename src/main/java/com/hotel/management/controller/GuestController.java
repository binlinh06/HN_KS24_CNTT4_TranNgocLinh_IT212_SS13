package com.hotel.management.controller;

import com.hotel.management.dto.GuestDTO;
import com.hotel.management.exception.ApiResponse;
import com.hotel.management.service.GuestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/guests")
@Tag(name = "Guest Management", description = "APIs for administering guest profiles")
public class GuestController {

    private final GuestService guestService;

    public GuestController(GuestService guestService) {
        this.guestService = guestService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER', 'ROLE_RECEPTIONIST', 'ROLE_MANAGER')")
    @Operation(summary = "Register a new guest", description = "Manually creates a new guest profile. Requires RECEPTIONIST or MANAGER role.")
    public ResponseEntity<ApiResponse<GuestDTO>> createGuest(@Valid @RequestBody GuestDTO guestDTO) {
        GuestDTO created = guestService.createGuest(guestDTO);
        return new ResponseEntity<>(ApiResponse.success(created, "Guest registered successfully"), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER', 'ROLE_RECEPTIONIST', 'ROLE_MANAGER')")
    @Operation(summary = "Get guest by ID", description = "Retrieves a guest profile. Requires RECEPTIONIST or MANAGER role.")
    public ResponseEntity<ApiResponse<GuestDTO>> getGuestById(
            @Parameter(description = "ID of the guest profile to retrieve", required = true)
            @PathVariable Integer id) {
        GuestDTO guest = guestService.getGuestById(id);
        return ResponseEntity.ok(ApiResponse.success(guest, "Guest profile retrieved"));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER', 'ROLE_RECEPTIONIST', 'ROLE_MANAGER')")
    @Operation(summary = "Get all guest profiles", description = "Retrieves all active guests. Requires RECEPTIONIST or MANAGER role.")
    public ResponseEntity<ApiResponse<List<GuestDTO>>> getAllGuests() {
        List<GuestDTO> guests = guestService.getAllGuests();
        return ResponseEntity.ok(ApiResponse.success(guests, "Guest profiles list loaded"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER', 'ROLE_RECEPTIONIST', 'ROLE_MANAGER')")
    @Operation(summary = "Update guest details", description = "Updates details of a guest. Requires RECEPTIONIST or MANAGER role.")
    public ResponseEntity<ApiResponse<GuestDTO>> updateGuest(
            @Parameter(description = "ID of the guest to update", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody GuestDTO guestDTO) {
        GuestDTO updated = guestService.updateGuest(id, guestDTO);
        return ResponseEntity.ok(ApiResponse.success(updated, "Guest profile updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ROLE_MANAGER')")
    @Operation(summary = "Soft delete guest profile", description = "Flags a guest profile as deleted. Requires MANAGER role.")
    public ResponseEntity<ApiResponse<String>> deleteGuest(
            @Parameter(description = "ID of the guest to soft-delete", required = true)
            @PathVariable Integer id) {
        guestService.deleteGuest(id);
        return ResponseEntity.ok(ApiResponse.success("Guest profile deleted successfully", "Guest profile soft-deleted"));
    }
}
