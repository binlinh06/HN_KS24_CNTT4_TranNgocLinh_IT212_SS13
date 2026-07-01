package com.hotel.management.service.impl;

import com.hotel.management.dto.RoomDTO;
import com.hotel.management.entity.Room;
import com.hotel.management.entity.RoomStatus;
import com.hotel.management.entity.RoomType;
import com.hotel.management.exception.CustomException;
import com.hotel.management.repository.RoomRepository;
import com.hotel.management.repository.RoomStatusRepository;
import com.hotel.management.repository.RoomTypeRepository;
import com.hotel.management.service.RoomService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;
    private final RoomStatusRepository roomStatusRepository;

    public RoomServiceImpl(RoomRepository roomRepository, RoomTypeRepository roomTypeRepository,
                           RoomStatusRepository roomStatusRepository) {
        this.roomRepository = roomRepository;
        this.roomTypeRepository = roomTypeRepository;
        this.roomStatusRepository = roomStatusRepository;
    }

    private RoomDTO convertToDTO(Room room) {
        return RoomDTO.builder()
                .roomId(room.getRoomId())
                .roomTypeId(room.getRoomType().getRoomTypeId())
                .roomStatusId(room.getRoomStatus().getRoomStatusId())
                .roomNumber(room.getRoomNumber())
                .floor(room.getFloor())
                .build();
    }

    @Override
    @Transactional
    public RoomDTO createRoom(RoomDTO roomDTO) {
        RoomType roomType = roomTypeRepository.findById(roomDTO.getRoomTypeId())
                .orElseThrow(() -> new CustomException("Room type not found", HttpStatus.NOT_FOUND));

        RoomStatus roomStatus = roomStatusRepository.findById(roomDTO.getRoomStatusId())
                .orElseThrow(() -> new CustomException("Room status not found", HttpStatus.NOT_FOUND));

        Room room = Room.builder()
                .roomType(roomType)
                .roomStatus(roomStatus)
                .roomNumber(roomDTO.getRoomNumber())
                .floor(roomDTO.getFloor())
                .build();

        Room savedRoom = roomRepository.save(room);
        return convertToDTO(savedRoom);
    }

    @Override
    public RoomDTO getRoomById(Integer id) {
        Room room = roomRepository.findById(id)
                .filter(r -> r.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Room not found with ID: " + id, HttpStatus.NOT_FOUND));
        return convertToDTO(room);
    }

    @Override
    public List<RoomDTO> getAllRooms() {
        return roomRepository.findAll().stream()
                .filter(r -> r.getDeletedAt() == null)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RoomDTO updateRoom(Integer id, RoomDTO roomDTO) {
        Room room = roomRepository.findById(id)
                .filter(r -> r.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Room not found with ID: " + id, HttpStatus.NOT_FOUND));

        RoomType roomType = roomTypeRepository.findById(roomDTO.getRoomTypeId())
                .orElseThrow(() -> new CustomException("Room type not found", HttpStatus.NOT_FOUND));

        RoomStatus roomStatus = roomStatusRepository.findById(roomDTO.getRoomStatusId())
                .orElseThrow(() -> new CustomException("Room status not found", HttpStatus.NOT_FOUND));

        room.setRoomType(roomType);
        room.setRoomStatus(roomStatus);
        room.setRoomNumber(roomDTO.getRoomNumber());
        room.setFloor(roomDTO.getFloor());

        Room updatedRoom = roomRepository.save(room);
        return convertToDTO(updatedRoom);
    }

    @Override
    @Transactional
    public void deleteRoom(Integer id) {
        Room room = roomRepository.findById(id)
                .filter(r -> r.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Room not found with ID: " + id, HttpStatus.NOT_FOUND));

        // Soft Delete
        room.setDeletedAt(LocalDateTime.now());
        roomRepository.save(room);
    }
}
