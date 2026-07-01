package com.hotel.management.repository;

import com.hotel.management.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    List<Payment> findByFolioFolioId(Integer folioId);
}
