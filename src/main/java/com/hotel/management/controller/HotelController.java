package com.hotel.management.controller;

import com.hotel.management.dto.HotelDTO;
import com.hotel.management.exception.ApiResponse;
import com.hotel.management.service.HotelService;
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
@RequestMapping("/api/v1/hotels")
@Tag(name = "Hotel Management", description = "APIs for administering hotels")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ROLE_MANAGER')")
    @Operation(summary = "Create a new hotel", description = "Creates a new hotel record in the system. Requires MANAGER role.")
    public ResponseEntity<ApiResponse<HotelDTO>> createHotel(@Valid @RequestBody HotelDTO hotelDTO) {
        HotelDTO created = hotelService.createHotel(hotelDTO);
        return new ResponseEntity<>(ApiResponse.success(created, "Hotel created successfully"), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get hotel by ID", description = "Retrieves details of an active hotel using its ID.")
    public ResponseEntity<ApiResponse<HotelDTO>> getHotelById(
            @Parameter(description = "ID of the hotel to be retrieved", required = true)
            @PathVariable Integer id) {
        HotelDTO hotel = hotelService.getHotelById(id);
        return ResponseEntity.ok(ApiResponse.success(hotel, "Hotel retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all active hotels", description = "Retrieves a list of all active hotels in the system.")
    public ResponseEntity<ApiResponse<List<HotelDTO>>> getAllHotels() {
        List<HotelDTO> hotels = hotelService.getAllHotels();
        return ResponseEntity.ok(ApiResponse.success(hotels, "All active hotels loaded"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ROLE_MANAGER')")
    @Operation(summary = "Update hotel details", description = "Updates details of an existing hotel using its ID. Requires MANAGER role.")
    public ResponseEntity<ApiResponse<HotelDTO>> updateHotel(
            @Parameter(description = "ID of the hotel to be updated", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody HotelDTO hotelDTO) {
        HotelDTO updated = hotelService.updateHotel(id, hotelDTO);
        return ResponseEntity.ok(ApiResponse.success(updated, "Hotel updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ROLE_MANAGER')")
    @Operation(summary = "Soft delete hotel", description = "Marks a hotel as deleted in the database without physical removal. Requires MANAGER role.")
    public ResponseEntity<ApiResponse<String>> deleteHotel(
            @Parameter(description = "ID of the hotel to be soft-deleted", required = true)
            @PathVariable Integer id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.ok(ApiResponse.success("Hotel deleted successfully", "Hotel soft-deleted"));
    }
}
