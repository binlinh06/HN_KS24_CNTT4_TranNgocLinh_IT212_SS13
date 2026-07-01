package com.hotel.management.repository;

import com.hotel.management.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Integer> {
    List<Reservation> findByGuestGuestId(Integer guestId);
    List<Reservation> findByBookingStatusStatusName(String statusName);
}
