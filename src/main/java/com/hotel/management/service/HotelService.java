package com.hotel.management.service;

import com.hotel.management.dto.HotelDTO;
import java.util.List;

public interface HotelService {
    HotelDTO createHotel(HotelDTO hotelDTO);
    HotelDTO getHotelById(Integer id);
    List<HotelDTO> getAllHotels();
    HotelDTO updateHotel(Integer id, HotelDTO hotelDTO);
    void deleteHotel(Integer id);
}
