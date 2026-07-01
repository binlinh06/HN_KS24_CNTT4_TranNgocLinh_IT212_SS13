package com.hotel.management.controller;

import com.hotel.management.dto.PaymentRequest;
import com.hotel.management.dto.PaymentResponse;
import com.hotel.management.exception.ApiResponse;
import com.hotel.management.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/folios")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{folioId}/payments")
    @PreAuthorize("hasAnyRole('RECEPTIONIST', 'MANAGER', 'ROLE_RECEPTIONIST', 'ROLE_MANAGER')")
    public ResponseEntity<ApiResponse<PaymentResponse>> postPayment(
            @PathVariable Integer folioId,
            @Valid @RequestBody PaymentRequest paymentRequest) {

        PaymentResponse response = paymentService.postPayment(folioId, paymentRequest);
        return ResponseEntity.ok(ApiResponse.success(response, "Payment posted successfully"));
    }
}
