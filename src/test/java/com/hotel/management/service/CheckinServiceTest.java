package com.hotel.management.service;

import com.hotel.management.dto.CheckinRequest;
import com.hotel.management.dto.CheckinResponse;
import com.hotel.management.dto.GuestDTO;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckinServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private RoomRepository roomRepository;
    @Mock
    private ReservationRoomRepository reservationRoomRepository;
    @Mock
    private GuestRepository guestRepository;
    @Mock
    private BookingStatusRepository bookingStatusRepository;
    @Mock
    private RoomStatusRepository roomStatusRepository;

    @InjectMocks
    private CheckinService checkinService;

    private Reservation reservation;
    private Room room;
    private RoomStatus cleanStatus;
    private RoomStatus occupiedStatus;
    private BookingStatus confirmedStatus;
    private BookingStatus checkedInStatus;
    private Guest guest;
    private ReservationRoom reservationRoom;
    private CheckinRequest checkinRequest;

    @BeforeEach
    void setUp() {
        cleanStatus = RoomStatus.builder().roomStatusId(1).statusName("Clean Vacant").build();
        occupiedStatus = RoomStatus.builder().roomStatusId(2).statusName("Occupied").build();
        confirmedStatus = BookingStatus.builder().bookingStatusId(1).statusName("Confirmed").build();
        checkedInStatus = BookingStatus.builder().bookingStatusId(2).statusName("CheckedIn").build();

        guest = Guest.builder()
                .guestId(1)
                .firstName("John")
                .lastName("Doe")
                .email("john@doe.com")
                .phone("123456789")
                .documentType("Passport")
                .documentNumber("P1234")
                .nationality("USA")
                .build();

        reservation = Reservation.builder()
                .reservationId(100)
                .guest(guest)
                .bookingStatus(confirmedStatus)
                .checkInDate(LocalDate.now())
                .checkOutDate(LocalDate.now().plusDays(2))
                .totalAmount(BigDecimal.valueOf(2000000))
                .build();

        room = Room.builder()
                .roomId(200)
                .roomNumber("202")
                .floor(2)
                .roomStatus(cleanStatus)
                .build();

        RoomType roomType = RoomType.builder().roomTypeId(10).name("Deluxe").build();
        reservationRoom = ReservationRoom.builder()
                .reservationRoomId(1)
                .reservation(reservation)
                .roomType(roomType)
                .pricePerNight(BigDecimal.valueOf(1000000))
                .build();

        GuestDTO guestDTO = GuestDTO.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john@doe.com")
                .phone("123456789")
                .documentType("Passport")
                .documentNumber("P1234")
                .nationality("USA")
                .build();

        checkinRequest = new CheckinRequest();
        checkinRequest.setAssignedRoomId(200);
        checkinRequest.setOcrDocumentData(guestDTO);
    }

    @Test
    void checkIn_Success() {
        when(reservationRepository.findById(100)).thenReturn(Optional.of(reservation));
        when(roomRepository.findById(200)).thenReturn(Optional.of(room));
        when(reservationRoomRepository.findByReservationReservationId(100))
                .thenReturn(Collections.singletonList(reservationRoom));
        when(bookingStatusRepository.findByStatusName("CheckedIn")).thenReturn(Optional.of(checkedInStatus));
        when(roomStatusRepository.findByStatusName("Occupied")).thenReturn(Optional.of(occupiedStatus));
        when(guestRepository.save(any(Guest.class))).thenReturn(guest);

        CheckinResponse response = checkinService.checkIn(100, checkinRequest);

        assertNotNull(response);
        assertEquals(100, response.getReservationId());
        assertEquals(200, response.getAssignedRoomId());
        assertEquals("202", response.getRoomNumber());
        assertEquals("CheckedIn", response.getStatus());
        assertTrue(response.getKeyCardCode().startsWith("KC-202-"));

        verify(reservationRepository, times(1)).save(reservation);
        verify(roomRepository, times(1)).save(room);
        verify(reservationRoomRepository, times(1)).save(reservationRoom);
    }

    @Test
    void checkIn_ReservationNotFound() {
        when(reservationRepository.findById(100)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> 
            checkinService.checkIn(100, checkinRequest)
        );

        assertEquals("Booking reservation not found", exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void checkIn_InvalidReservationStatus() {
        reservation.setBookingStatus(checkedInStatus);
        when(reservationRepository.findById(100)).thenReturn(Optional.of(reservation));

        CustomException exception = assertThrows(CustomException.class, () -> 
            checkinService.checkIn(100, checkinRequest)
        );

        assertTrue(exception.getMessage().contains("Reservation cannot be checked in"));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    void checkIn_RoomNotFound() {
        when(reservationRepository.findById(100)).thenReturn(Optional.of(reservation));
        when(roomRepository.findById(200)).thenReturn(Optional.empty());

        CustomException exception = assertThrows(CustomException.class, () -> 
            checkinService.checkIn(100, checkinRequest)
        );

        assertEquals("Room not found", exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }

    @Test
    void checkIn_RoomNotClean() {
        RoomStatus dirtyStatus = RoomStatus.builder().roomStatusId(3).statusName("Dirty").build();
        room.setRoomStatus(dirtyStatus);

        when(reservationRepository.findById(100)).thenReturn(Optional.of(reservation));
        when(roomRepository.findById(200)).thenReturn(Optional.of(room));

        CustomException exception = assertThrows(CustomException.class, () -> 
            checkinService.checkIn(100, checkinRequest)
        );

        assertEquals("Room must be clean and vacant to check-in", exception.getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }
}
