package com.hotel.management.controller;

import com.hotel.management.dto.CheckoutResponse;
import com.hotel.management.exception.ApiResponse;
import com.hotel.management.service.CheckoutService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/{bookingId}/check-out")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER', 'ROLE_RECEPTIONIST', 'ROLE_MANAGER')")
    public ResponseEntity<ApiResponse<CheckoutResponse>> checkOut(@PathVariable Integer bookingId) {
        CheckoutResponse response = checkoutService.checkOut(bookingId);
        return ResponseEntity.ok(ApiResponse.success(response, "Check-out completed successfully"));
    }
}
