package com.hotel.management.repository;

import com.hotel.management.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomTypeRepository extends JpaRepository<RoomType, Integer> {
    List<RoomType> findByHotelHotelId(Integer hotelId);
}
