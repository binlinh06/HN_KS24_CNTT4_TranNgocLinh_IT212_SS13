package com.hotel.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private Integer paymentId;
    private Integer folioId;
    private BigDecimal amountPaid;
    private String paymentMethod;
    private String paymentStatus;
    private BigDecimal remainingBalance;
}
