package com.hotel.management.controller;

import com.hotel.management.dto.RoomDTO;
import com.hotel.management.exception.ApiResponse;
import com.hotel.management.service.RoomService;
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
@RequestMapping("/api/v1/rooms")
@Tag(name = "Room Management", description = "APIs for administering hotel rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ROLE_MANAGER')")
    @Operation(summary = "Create a new room", description = "Adds a new room to a specific hotel. Requires MANAGER role.")
    public ResponseEntity<ApiResponse<RoomDTO>> createRoom(@Valid @RequestBody RoomDTO roomDTO) {
        RoomDTO created = roomService.createRoom(roomDTO);
        return new ResponseEntity<>(ApiResponse.success(created, "Room created successfully"), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get room by ID", description = "Retrieves room details based on its unique ID.")
    public ResponseEntity<ApiResponse<RoomDTO>> getRoomById(
            @Parameter(description = "ID of the room to retrieve", required = true)
            @PathVariable Integer id) {
        RoomDTO room = roomService.getRoomById(id);
        return ResponseEntity.ok(ApiResponse.success(room, "Room retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get all rooms", description = "Retrieves a list of all active rooms in the database.")
    public ResponseEntity<ApiResponse<List<RoomDTO>>> getAllRooms() {
        List<RoomDTO> rooms = roomService.getAllRooms();
        return ResponseEntity.ok(ApiResponse.success(rooms, "All active rooms loaded"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ROLE_MANAGER')")
    @Operation(summary = "Update room details", description = "Updates details of a room (number, floor, type, status). Requires MANAGER role.")
    public ResponseEntity<ApiResponse<RoomDTO>> updateRoom(
            @Parameter(description = "ID of the room to update", required = true)
            @PathVariable Integer id,
            @Valid @RequestBody RoomDTO roomDTO) {
        RoomDTO updated = roomService.updateRoom(id, roomDTO);
        return ResponseEntity.ok(ApiResponse.success(updated, "Room updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ROLE_MANAGER')")
    @Operation(summary = "Soft delete room", description = "Flags a room as deleted. Requires MANAGER role.")
    public ResponseEntity<ApiResponse<String>> deleteRoom(
            @Parameter(description = "ID of the room to soft-delete", required = true)
            @PathVariable Integer id) {
        roomService.deleteRoom(id);
        return ResponseEntity.ok(ApiResponse.success("Room deleted successfully", "Room soft-deleted"));
    }
}
