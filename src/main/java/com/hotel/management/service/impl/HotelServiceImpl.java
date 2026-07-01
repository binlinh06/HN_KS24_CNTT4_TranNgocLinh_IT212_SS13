package com.hotel.management.service.impl;

import com.hotel.management.dto.HotelDTO;
import com.hotel.management.entity.Hotel;
import com.hotel.management.exception.CustomException;
import com.hotel.management.repository.HotelRepository;
import com.hotel.management.service.HotelService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;

    public HotelServiceImpl(HotelRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    private HotelDTO convertToDTO(Hotel hotel) {
        return HotelDTO.builder()
                .hotelId(hotel.getHotelId())
                .name(hotel.getName())
                .address(hotel.getAddress())
                .phone(hotel.getPhone())
                .email(hotel.getEmail())
                .rating(hotel.getRating())
                .build();
    }

    private Hotel convertToEntity(HotelDTO dto) {
        return Hotel.builder()
                .hotelId(dto.getHotelId())
                .name(dto.getName())
                .address(dto.getAddress())
                .phone(dto.getPhone())
                .email(dto.getEmail())
                .rating(dto.getRating())
                .build();
    }

    @Override
    @Transactional
    public HotelDTO createHotel(HotelDTO hotelDTO) {
        Hotel hotel = convertToEntity(hotelDTO);
        Hotel savedHotel = hotelRepository.save(hotel);
        return convertToDTO(savedHotel);
    }

    @Override
    public HotelDTO getHotelById(Integer id) {
        Hotel hotel = hotelRepository.findById(id)
                .filter(h -> h.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Hotel not found with ID: " + id, HttpStatus.NOT_FOUND));
        return convertToDTO(hotel);
    }

    @Override
    public List<HotelDTO> getAllHotels() {
        return hotelRepository.findAll().stream()
                .filter(h -> h.getDeletedAt() == null)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public HotelDTO updateHotel(Integer id, HotelDTO hotelDTO) {
        Hotel hotel = hotelRepository.findById(id)
                .filter(h -> h.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Hotel not found with ID: " + id, HttpStatus.NOT_FOUND));

        hotel.setName(hotelDTO.getName());
        hotel.setAddress(hotelDTO.getAddress());
        hotel.setPhone(hotelDTO.getPhone());
        hotel.setEmail(hotelDTO.getEmail());
        hotel.setRating(hotelDTO.getRating());

        Hotel updatedHotel = hotelRepository.save(hotel);
        return convertToDTO(updatedHotel);
    }

    @Override
    @Transactional
    public void deleteHotel(Integer id) {
        Hotel hotel = hotelRepository.findById(id)
                .filter(h -> h.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Hotel not found with ID: " + id, HttpStatus.NOT_FOUND));

        // Soft Delete
        hotel.setDeletedAt(LocalDateTime.now());
        hotelRepository.save(hotel);
    }
}
