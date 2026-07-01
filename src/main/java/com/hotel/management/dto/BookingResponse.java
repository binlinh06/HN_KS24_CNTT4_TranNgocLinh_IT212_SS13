package com.hotel.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponse {
    private Integer reservationId;
    private String bookingCode;
    private String status;
    private BigDecimal totalAmount;
    private LocalDateTime expiresAt;
    private String paymentRedirectUrl;
}
