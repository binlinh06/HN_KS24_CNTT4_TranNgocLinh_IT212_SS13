package com.hotel.management.service;

import com.hotel.management.dto.CheckinRequest;
import com.hotel.management.dto.CheckinResponse;
import com.hotel.management.entity.*;
import com.hotel.management.exception.CustomException;
import com.hotel.management.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CheckinService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final ReservationRoomRepository reservationRoomRepository;
    private final GuestRepository guestRepository;
    private final BookingStatusRepository bookingStatusRepository;
    private final RoomStatusRepository roomStatusRepository;

    public CheckinService(ReservationRepository reservationRepository, RoomRepository roomRepository,
                          ReservationRoomRepository reservationRoomRepository, GuestRepository guestRepository,
                          BookingStatusRepository bookingStatusRepository, RoomStatusRepository roomStatusRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.reservationRoomRepository = reservationRoomRepository;
        this.guestRepository = guestRepository;
        this.bookingStatusRepository = bookingStatusRepository;
        this.roomStatusRepository = roomStatusRepository;
    }

    @Transactional
    public CheckinResponse checkIn(Integer bookingId, CheckinRequest request) {
        Reservation reservation = reservationRepository.findById(bookingId)
                .orElseThrow(() -> new CustomException("Booking reservation not found", HttpStatus.NOT_FOUND));

        String currentStatus = reservation.getBookingStatus().getStatusName();
        if (currentStatus.equalsIgnoreCase("CheckedIn") || currentStatus.equalsIgnoreCase("CheckedOut") || currentStatus.equalsIgnoreCase("Cancelled")) {
            throw new CustomException("Reservation cannot be checked in because its current status is: " + currentStatus, HttpStatus.BAD_REQUEST);
        }

        Room room = roomRepository.findById(request.getAssignedRoomId())
                .orElseThrow(() -> new CustomException("Room not found", HttpStatus.NOT_FOUND));

        if (!room.getRoomStatus().getStatusName().equalsIgnoreCase("Clean Vacant") && !room.getRoomStatus().getStatusName().equalsIgnoreCase("Clean")) {
            throw new CustomException("Room must be clean and vacant to check-in", HttpStatus.BAD_REQUEST);
        }

        // Update Guest with OCR information
        Guest guest = reservation.getGuest();
        guest.setFirstName(request.getOcrDocumentData().getFirstName());
        guest.setLastName(request.getOcrDocumentData().getLastName());
        guest.setDocumentType(request.getOcrDocumentData().getDocumentType());
        guest.setDocumentNumber(request.getOcrDocumentData().getDocumentNumber());
        guest.setNationality(request.getOcrDocumentData().getNationality());
        guestRepository.save(guest);

        // Assign Room
        List<ReservationRoom> resRooms = reservationRoomRepository.findByReservationReservationId(bookingId);
        if (resRooms.isEmpty()) {
            throw new CustomException("No room details found for this reservation", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        ReservationRoom resRoom = resRooms.getFirst();
        resRoom.setAssignedRoom(room);
        reservationRoomRepository.save(resRoom);

        // Update Booking Status to CheckedIn
        BookingStatus checkedInStatus = bookingStatusRepository.findByStatusName("CheckedIn")
                .orElseGet(() -> bookingStatusRepository.save(BookingStatus.builder().statusName("CheckedIn").build()));
        reservation.setBookingStatus(checkedInStatus);
        reservationRepository.save(reservation);

        // Update Room Status to Occupied
        RoomStatus occupiedStatus = roomStatusRepository.findByStatusName("Occupied")
                .orElseGet(() -> roomStatusRepository.save(RoomStatus.builder().statusName("Occupied").build()));
        room.setRoomStatus(occupiedStatus);
        roomRepository.save(room);

        // Generate Key card code
        String keyCardCode = "KC-" + room.getRoomNumber() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        return CheckinResponse.builder()
                .reservationId(reservation.getReservationId())
                .assignedRoomId(room.getRoomId())
                .roomNumber(room.getRoomNumber())
                .status("CheckedIn")
                .keyCardCode(keyCardCode)
                .checkInTime(LocalDateTime.now())
                .build();
    }
}
