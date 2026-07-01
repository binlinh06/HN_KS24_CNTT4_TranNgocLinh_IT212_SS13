package com.hotel.management.repository;

import com.hotel.management.entity.RoomStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RoomStatusRepository extends JpaRepository<RoomStatus, Integer> {
    Optional<RoomStatus> findByStatusName(String statusName);
}
