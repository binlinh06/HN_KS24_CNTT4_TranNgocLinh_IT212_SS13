package com.hotel.management.repository;

import com.hotel.management.entity.ReservationRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRoomRepository extends JpaRepository<ReservationRoom, Integer> {
    List<ReservationRoom> findByReservationReservationId(Integer reservationId);
}
