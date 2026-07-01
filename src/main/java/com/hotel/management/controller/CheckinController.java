package com.hotel.management.controller;

import com.hotel.management.dto.CheckinRequest;
import com.hotel.management.dto.CheckinResponse;
import com.hotel.management.exception.ApiResponse;
import com.hotel.management.service.CheckinService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class CheckinController {

    private final CheckinService checkinService;

    public CheckinController(CheckinService checkinService) {
        this.checkinService = checkinService;
    }

    @PostMapping("/{bookingId}/check-in")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER', 'ROLE_RECEPTIONIST', 'ROLE_MANAGER')")
    public ResponseEntity<ApiResponse<CheckinResponse>> checkIn(
            @PathVariable Integer bookingId,
            @Valid @RequestBody CheckinRequest checkinRequest) {

        CheckinResponse response = checkinService.checkIn(bookingId, checkinRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Check-in completed successfully"));
    }
}
