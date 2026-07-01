package com.hotel.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckoutResponse {
    private Integer reservationId;
    private Integer folioId;
    private String roomNumber;
    private String status;
    private LocalDateTime checkOutTime;
    private String invoiceNumber;
}
