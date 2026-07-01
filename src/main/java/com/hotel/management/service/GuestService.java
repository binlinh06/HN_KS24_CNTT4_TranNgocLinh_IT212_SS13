package com.hotel.management.service;

import com.hotel.management.dto.GuestDTO;
import java.util.List;

public interface GuestService {
    GuestDTO createGuest(GuestDTO guestDTO);
    GuestDTO getGuestById(Integer id);
    List<GuestDTO> getAllGuests();
    GuestDTO updateGuest(Integer id, GuestDTO guestDTO);
    void deleteGuest(Integer id);
}
