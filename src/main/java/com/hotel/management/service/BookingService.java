package com.hotel.management.service;

import com.hotel.management.dto.*;
import com.hotel.management.entity.*;
import com.hotel.management.exception.CustomException;
import com.hotel.management.mapper.DtoMapper;
import com.hotel.management.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationRoomRepository reservationRoomRepository;
    private final FolioRepository folioRepository;
    private final BookingStatusRepository bookingStatusRepository;
    private final PaymentStatusRepository paymentStatusRepository;

    public BookingService(RoomTypeRepository roomTypeRepository, RoomRepository roomRepository,
                          GuestRepository guestRepository, ReservationRepository reservationRepository,
                          ReservationRoomRepository reservationRoomRepository, FolioRepository folioRepository,
                          BookingStatusRepository bookingStatusRepository, PaymentStatusRepository paymentStatusRepository) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.guestRepository = guestRepository;
        this.reservationRepository = reservationRepository;
        this.reservationRoomRepository = reservationRoomRepository;
        this.folioRepository = folioRepository;
        this.bookingStatusRepository = bookingStatusRepository;
        this.paymentStatusRepository = paymentStatusRepository;
    }

    public List<RoomSearchResponse> searchAvailableRooms(LocalDate checkIn, LocalDate checkOut, Integer guests) {
        if (checkOut.isBefore(checkIn) || checkOut.isEqual(checkIn)) {
            throw new CustomException("Check-out date must be after check-in date", HttpStatus.BAD_REQUEST);
        }

        List<RoomType> roomTypes = roomTypeRepository.findAll();
        List<RoomSearchResponse> responses = new ArrayList<>();

        for (RoomType type : roomTypes) {
            List<Room> allRoomsOfType = roomRepository.findByRoomTypeRoomTypeId(type.getRoomTypeId());
            
            // Simple mock query or exact count. Let's count rooms minus active reservations in date range
            long bookedCount = reservationRoomRepository.findAll().stream()
                    .filter(rr -> rr.getRoomType().getRoomTypeId().equals(type.getRoomTypeId()))
                    .filter(rr -> {
                        Reservation res = rr.getReservation();
                        String status = res.getBookingStatus().getStatusName();
                        if (status.equalsIgnoreCase("Cancelled") || status.equalsIgnoreCase("NoShow")) {
                            return false;
                        }
                        // Check date overlap
                        return !(checkOut.isBefore(res.getCheckInDate()) || checkIn.isAfter(res.getCheckOutDate()));
                    })
                    .count();

            int availableCount = Math.max(0, allRoomsOfType.size() - (int) bookedCount);

            if (type.getMaxOccupancy() >= guests) {
                responses.add(RoomSearchResponse.builder()
                        .roomTypeId(type.getRoomTypeId())
                        .name(type.getName())
                        .basePrice(type.getBasePrice())
                        .maxOccupancy(type.getMaxOccupancy())
                        .bedType(type.getBedType())
                        .availableCount(availableCount)
                        .build());
            }
        }

        return responses;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        // Validate dates
        if (request.getCheckOutDate().isBefore(request.getCheckInDate()) || request.getCheckOutDate().isEqual(request.getCheckInDate())) {
            throw new CustomException("Check-out date must be after check-in date", HttpStatus.BAD_REQUEST);
        }

        RoomType roomType = roomTypeRepository.findById(request.getRoomTypeId())
                .orElseThrow(() -> new CustomException("Room type not found", HttpStatus.NOT_FOUND));

        // Check availability
        List<RoomSearchResponse> available = searchAvailableRooms(request.getCheckInDate(), request.getCheckOutDate(), 1);
        RoomSearchResponse selectedType = available.stream()
                .filter(r -> r.getRoomTypeId().equals(roomType.getRoomTypeId()))
                .findFirst()
                .orElseThrow(() -> new CustomException("Room type not available for these dates", HttpStatus.CONFLICT));

        if (selectedType.getAvailableCount() <= 0) {
            throw new CustomException("No rooms left for this room type", HttpStatus.CONFLICT);
        }

        // Save Guest
        Guest guest = guestRepository.findByEmail(request.getGuest().getEmail())
                .orElseGet(() -> DtoMapper.toGuest(request.getGuest()));
        
        // Ensure values
        if (guest.getMembershipTier() == null) guest.setMembershipTier("Silver");
        if (guest.getLoyaltyPoints() == null) guest.setLoyaltyPoints(0);
        guest = guestRepository.save(guest);

        // Booking status
        BookingStatus status = bookingStatusRepository.findByStatusName("Pending")
                .orElseGet(() -> bookingStatusRepository.save(BookingStatus.builder().statusName("Pending").build()));

        // Calculate amount
        long days = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        BigDecimal totalAmount = roomType.getBasePrice().multiply(BigDecimal.valueOf(days));

        // Create Reservation
        Reservation reservation = Reservation.builder()
                .guest(guest)
                .bookingStatus(status)
                .bookingDate(LocalDateTime.now())
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .totalAmount(totalAmount)
                .build();
        reservation = reservationRepository.save(reservation);

        // Create Reservation Room detail
        ReservationRoom reservationRoom = ReservationRoom.builder()
                .reservation(reservation)
                .roomType(roomType)
                .pricePerNight(roomType.getBasePrice())
                .build();
        reservationRoomRepository.save(reservationRoom);

        // Create Folio
        PaymentStatus unpaidStatus = paymentStatusRepository.findByStatusName("Unpaid")
                .orElseGet(() -> paymentStatusRepository.save(PaymentStatus.builder().statusName("Unpaid").build()));

        Folio folio = Folio.builder()
                .reservation(reservation)
                .paymentStatus(unpaidStatus)
                .totalCharges(totalAmount)
                .totalPayments(BigDecimal.ZERO)
                .balance(totalAmount)
                .build();
        folioRepository.save(folio);

        // Generate redirect payment URL (mock)
        String bookingCode = "BK-" + LocalDate.now().toString().replace("-", "") + "-" + reservation.getReservationId();
        String paymentUrl = "https://sandbox.vnpayment.vn/payment/gateway/" + UUID.randomUUID().toString();

        return BookingResponse.builder()
                .reservationId(reservation.getReservationId())
                .bookingCode(bookingCode)
                .status("Pending")
                .totalAmount(totalAmount)
                .expiresAt(LocalDateTime.now().plusMinutes(10))
                .paymentRedirectUrl(paymentUrl)
                .build();
    }
}
