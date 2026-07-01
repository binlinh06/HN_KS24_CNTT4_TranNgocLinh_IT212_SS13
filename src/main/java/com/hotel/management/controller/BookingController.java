package com.hotel.management.controller;

import com.hotel.management.dto.BookingRequest;
import com.hotel.management.dto.BookingResponse;
import com.hotel.management.dto.RoomSearchResponse;
import com.hotel.management.exception.ApiResponse;
import com.hotel.management.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping("/rooms/search")
    public ResponseEntity<ApiResponse<List<RoomSearchResponse>>> searchRooms(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate check_in_date,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate check_out_date,
            @RequestParam(defaultValue = "1") Integer guests_count) {

        List<RoomSearchResponse> rooms = bookingService.searchAvailableRooms(check_in_date, check_out_date, guests_count);
        return ResponseEntity.ok(ApiResponse.success(rooms, "Available rooms loaded successfully"));
    }

    @PostMapping("/bookings")
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(@Valid @RequestBody BookingRequest bookingRequest) {
        BookingResponse booking = bookingService.createBooking(bookingRequest);
        return new ResponseEntity<>(ApiResponse.success(booking, "Booking created and room locked for 10 minutes"), HttpStatus.CREATED);
    }
}
