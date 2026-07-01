package com.hotel.management.service;

import com.hotel.management.dto.CheckoutResponse;
import com.hotel.management.entity.*;
import com.hotel.management.exception.CustomException;
import com.hotel.management.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckoutService {

    private final ReservationRepository reservationRepository;
    private final FolioRepository folioRepository;
    private final ReservationRoomRepository reservationRoomRepository;
    private final RoomRepository roomRepository;
    private final BookingStatusRepository bookingStatusRepository;
    private final RoomStatusRepository roomStatusRepository;

    public CheckoutService(ReservationRepository reservationRepository, FolioRepository folioRepository,
                           ReservationRoomRepository reservationRoomRepository, RoomRepository roomRepository,
                           BookingStatusRepository bookingStatusRepository, RoomStatusRepository roomStatusRepository) {
        this.reservationRepository = reservationRepository;
        this.folioRepository = folioRepository;
        this.reservationRoomRepository = reservationRoomRepository;
        this.roomRepository = roomRepository;
        this.bookingStatusRepository = bookingStatusRepository;
        this.roomStatusRepository = roomStatusRepository;
    }

    @Transactional
    public CheckoutResponse checkOut(Integer bookingId) {
        Reservation reservation = reservationRepository.findById(bookingId)
                .orElseThrow(() -> new CustomException("Booking reservation not found", HttpStatus.NOT_FOUND));

        Folio folio = folioRepository.findByReservationReservationId(bookingId)
                .orElseThrow(() -> new CustomException("Folio invoice not found for this reservation", HttpStatus.NOT_FOUND));

        // Check if folio has outstanding balance
        if (folio.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new CustomException("Cannot check-out. Outstanding folio balance: " + folio.getBalance() + " VND", HttpStatus.BAD_REQUEST);
        }

        // Change Room Status back to Dirty
        List<ReservationRoom> resRooms = reservationRoomRepository.findByReservationReservationId(bookingId);
        Room assignedRoom = null;
        if (!resRooms.isEmpty()) {
            ReservationRoom resRoom = resRooms.getFirst();
            assignedRoom = resRoom.getAssignedRoom();
            if (assignedRoom != null) {
                RoomStatus dirtyStatus = roomStatusRepository.findByStatusName("Dirty")
                        .orElseGet(() -> roomStatusRepository.save(RoomStatus.builder().statusName("Dirty").build()));
                assignedRoom.setRoomStatus(dirtyStatus);
                roomRepository.save(assignedRoom);
            }
        }

        // Update Reservation Status to CheckedOut
        BookingStatus checkedOutStatus = bookingStatusRepository.findByStatusName("CheckedOut")
                .orElseGet(() -> bookingStatusRepository.save(BookingStatus.builder().statusName("CheckedOut").build()));
        reservation.setBookingStatus(checkedOutStatus);
        reservationRepository.save(reservation);

        // Update Folio Status to Closed
        folio.setStatus("Closed");
        folioRepository.save(folio);

        // Generate Invoice Number
        String invoiceNumber = "INV-" + LocalDate.now().toString().replace("-", "") + "-" + reservation.getReservationId();

        return CheckoutResponse.builder()
                .reservationId(reservation.getReservationId())
                .folioId(folio.getFolioId())
                .roomNumber(assignedRoom != null ? assignedRoom.getRoomNumber() : "N/A")
                .status("CheckedOut")
                .checkOutTime(LocalDateTime.now())
                .invoiceNumber(invoiceNumber)
                .build();
    }
}
