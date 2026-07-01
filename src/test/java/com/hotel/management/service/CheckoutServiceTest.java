package com.hotel.management.service;

import com.hotel.management.dto.CheckoutResponse;
import com.hotel.management.entity.*;
import com.hotel.management.exception.CustomException;
import com.hotel.management.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private FolioRepository folioRepository;
    @Mock
    private ReservationRoomRepository reservationRoomRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private BookingStatusRepository bookingStatusRepository;
    @Mock
    private RoomStatusRepository roomStatusRepository;

    @InjectMocks
    private CheckoutService checkoutService;

    private Reservation reservation;
    private Folio folio;
    private Room room;
    private ReservationRoom reservationRoom;
    private BookingStatus checkedInStatus;
    private BookingStatus checkedOutStatus;
    private RoomStatus dirtyStatus;

    @BeforeEach
    void setUp() {
        checkedInStatus = BookingStatus.builder().bookingStatusId(2).statusName("CheckedIn").build();
        checkedOutStatus = BookingStatus.builder().bookingStatusId(3).statusName("CheckedOut").build();
        dirtyStatus = RoomStatus.builder().roomStatusId(3).statusName("Dirty").build();

        Guest guest = Guest.builder().guestId(1).firstName("John").lastName("Doe").build();

        reservation = Reservation.builder()
                .reservationId(100)
                .guest(guest)
                .bookingStatus(checkedInStatus)
                .checkInDate(LocalDate.now().minusDays(2))
                .checkOutDate(LocalDate.now())
                .totalAmount(BigDecimal.valueOf(2000000))
                .build();

        PaymentStatus paidStatus = PaymentStatus.builder().paymentStatusId(2).statusName("Paid").build();
        folio = Folio.builder()
                .folioId(500)
                .reservation(reservation)
                .paymentStatus(paidStatus)
                .totalCharges(BigDecimal.valueOf(2000000))
                .totalPayments(BigDecimal.valueOf(2000000))
                .balance(BigDecimal.ZERO)
                .build();

        room = Room.builder()
                .roomId(200)
                .roomNumber("202")
                .floor(2)
                .roomStatus(RoomStatus.builder().statusName("Occupied").build())
                .build();

        reservationRoom = ReservationRoom.builder()
                .reservationRoomId(1)
                .reservation(reservation)
                .assignedRoom(room)
                .pricePerNight(BigDecimal.valueOf(1000000))
                .build();
    }

    @Test
    void checkOut_Success() {
        when(reservationRepository.findById(100)).thenReturn(Optional.of(reservation));
        when(folioRepository.findByReservationReservationId(100)).thenReturn(Optional.of(folio));
        when(reservationRoomRepository.findByReservationReservationId(100))
                .thenReturn(Collections.singletonList(reservationRoom));
        when(roomStatusRepository.findByStatusName("Dirty")).thenReturn(Optional.of(dirtyStatus));
        when(bookingStatusRepository.findByStatusName("CheckedOut")).thenReturn(Optional.of(checkedOutStatus));

        CheckoutResponse response = checkoutService.checkOut(100);

        assertNotNull(response);
        assertEquals(100, response.getReservationId());
        assertEquals(500, response.getFolioId());
        assertEquals("202", response.getRoomNumber());
        assertEquals("CheckedOut", response.getStatus());
        assertNotNull(response.getInvoiceNumber());
        assertTrue(response.getInvoiceNumber().startsWith("INV-"));

        verify(roomRepository, times(1)).save(room);
        verify(reservationRepository, times(1)).save(reservation);
        verify(folioRepository, times(1)).save(folio);
    }

    @Test
    void checkOut_ReservationNotFound() {
        when(reservationRepository.findById(100)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> 
            checkoutService.checkOut(100)
        );

        assertEquals("Booking reservation not found", exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void checkOut_FolioNotFound() {
        when(reservationRepository.findById(100)).thenReturn(Optional.of(reservation));
        when(folioRepository.findByReservationReservationId(100)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> 
            checkoutService.checkOut(100)
        );

        assertEquals("Folio invoice not found for this reservation", exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void checkOut_OutstandingBalance() {
        folio.setBalance(BigDecimal.valueOf(500000));
        when(reservationRepository.findById(100)).thenReturn(Optional.of(reservation));
        when(folioRepository.findByReservationReservationId(100)).thenReturn(Optional.of(folio));

        CustomException exception = assertThrows(CustomException.class, () -> 
            checkoutService.checkOut(100)
        );

        assertTrue(exception.getMessage().contains("Cannot check-out. Outstanding folio balance"));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }
}
