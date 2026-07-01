package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "payment_statuses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_status_id")
    private Integer paymentStatusId;

    @Column(name = "status_name", nullable = false, unique = true, length = 50)
    private String statusName;

    // Relationships
    @OneToMany(mappedBy = "paymentStatus", fetch = FetchType.LAZY)
    private List<Folio> folios;

    @OneToMany(mappedBy = "paymentStatus", fetch = FetchType.LAZY)
    private List<Payment> payments;
}
