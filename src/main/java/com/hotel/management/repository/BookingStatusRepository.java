package com.hotel.management.repository;

import com.hotel.management.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BookingStatusRepository extends JpaRepository<BookingStatus, Integer> {
    Optional<BookingStatus> findByStatusName(String statusName);
}
