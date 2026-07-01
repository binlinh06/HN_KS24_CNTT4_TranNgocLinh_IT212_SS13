package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "booking_statuses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_status_id")
    private Integer bookingStatusId;

    @Column(name = "status_name", nullable = false, unique = true, length = 50)
    private String statusName;

    // Relationships
    @OneToMany(mappedBy = "bookingStatus", fetch = FetchType.LAZY)
    private List<Reservation> reservations;
}
