package com.hotel.management.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class BookingRequest {
    @NotNull(message = "Room type ID is required")
    private Integer roomTypeId;

    @NotNull(message = "Check-in date is required")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;

    @Valid
    @NotNull(message = "Guest details are required")
    private GuestDTO guest;

    @NotNull(message = "Payment method is required")
    private String paymentMethod;
}
