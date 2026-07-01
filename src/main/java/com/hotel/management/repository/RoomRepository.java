package com.hotel.management.repository;

import com.hotel.management.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Integer> {
    List<Room> findByRoomTypeRoomTypeIdAndRoomStatusStatusName(Integer roomTypeId, String statusName);
    List<Room> findByRoomTypeRoomTypeId(Integer roomTypeId);
}
