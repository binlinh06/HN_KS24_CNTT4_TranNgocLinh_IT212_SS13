package com.hotel.management.service;

import com.hotel.management.dto.PaymentRequest;
import com.hotel.management.dto.PaymentResponse;
import com.hotel.management.entity.Folio;
import com.hotel.management.entity.Payment;
import com.hotel.management.entity.PaymentStatus;
import com.hotel.management.exception.CustomException;
import com.hotel.management.repository.FolioRepository;
import com.hotel.management.repository.PaymentRepository;
import com.hotel.management.repository.PaymentStatusRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final FolioRepository folioRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentStatusRepository paymentStatusRepository;

    public PaymentService(FolioRepository folioRepository, PaymentRepository paymentRepository,
                          PaymentStatusRepository paymentStatusRepository) {
        this.folioRepository = folioRepository;
        this.paymentRepository = paymentRepository;
        this.paymentStatusRepository = paymentStatusRepository;
    }

    @Transactional
    public PaymentResponse postPayment(Integer folioId, PaymentRequest request) {
        Folio folio = folioRepository.findById(folioId)
                .orElseThrow(() -> new CustomException("Folio invoice not found", HttpStatus.NOT_FOUND));

        if (folio.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CustomException("This folio is already fully paid", HttpStatus.BAD_REQUEST);
        }

        BigDecimal paymentAmount = request.getAmount();

        // Calculate new payments and balance
        BigDecimal newPayments = folio.getTotalPayments().add(paymentAmount);
        BigDecimal newBalance = folio.getTotalCharges().subtract(newPayments);

        // Save Payment
        PaymentStatus transactionStatus = paymentStatusRepository.findByStatusName("Paid")
                .orElseGet(() -> paymentStatusRepository.save(PaymentStatus.builder().statusName("Paid").build()));

        Payment payment = Payment.builder()
                .folio(folio)
                .paymentStatus(transactionStatus)
                .paymentMethod(request.getPaymentMethod())
                .amount(paymentAmount)
                .paymentDate(LocalDateTime.now())
                .transactionReference(request.getTransactionReference())
                .build();
        payment = paymentRepository.save(payment);

        // Update Folio fields
        folio.setTotalPayments(newPayments);
        folio.setBalance(newBalance.max(BigDecimal.ZERO)); // balance should not be negative

        String finalStatusName = folio.getBalance().compareTo(BigDecimal.ZERO) <= 0 ? "Paid" : "PartiallyPaid";
        PaymentStatus finalFolioStatus = paymentStatusRepository.findByStatusName(finalStatusName)
                .orElseGet(() -> paymentStatusRepository.save(PaymentStatus.builder().statusName(finalStatusName).build()));
        
        folio.setPaymentStatus(finalFolioStatus);
        
        if (folio.getBalance().compareTo(BigDecimal.ZERO) <= 0) {
            folio.setStatus("Paid");
        }
        
        folioRepository.save(folio);

        return PaymentResponse.builder()
                .paymentId(payment.getPaymentId())
                .folioId(folio.getFolioId())
                .amountPaid(paymentAmount)
                .paymentMethod(payment.getPaymentMethod())
                .paymentStatus(finalStatusName)
                .remainingBalance(folio.getBalance())
                .build();
    }
}
