package com.hotel.management.service.impl;

import com.hotel.management.dto.GuestDTO;
import com.hotel.management.entity.Guest;
import com.hotel.management.exception.CustomException;
import com.hotel.management.mapper.DtoMapper;
import com.hotel.management.repository.GuestRepository;
import com.hotel.management.service.GuestService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GuestServiceImpl implements GuestService {

    private final GuestRepository guestRepository;

    public GuestServiceImpl(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Override
    @Transactional
    public GuestDTO createGuest(GuestDTO guestDTO) {
        if (guestRepository.findByEmail(guestDTO.getEmail()).isPresent()) {
            throw new CustomException("Email already exists: " + guestDTO.getEmail(), HttpStatus.BAD_REQUEST);
        }
        if (guestRepository.findByDocumentNumber(guestDTO.getDocumentNumber()).isPresent()) {
            throw new CustomException("Document number already exists: " + guestDTO.getDocumentNumber(), HttpStatus.BAD_REQUEST);
        }

        Guest guest = DtoMapper.toGuest(guestDTO);
        guest.setMembershipTier("Silver");
        guest.setLoyaltyPoints(0);
        Guest savedGuest = guestRepository.save(guest);
        return DtoMapper.toGuestDTO(savedGuest);
    }

    @Override
    public GuestDTO getGuestById(Integer id) {
        Guest guest = guestRepository.findById(id)
                .filter(g -> g.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Guest not found with ID: " + id, HttpStatus.NOT_FOUND));
        return DtoMapper.toGuestDTO(guest);
    }

    @Override
    public List<GuestDTO> getAllGuests() {
        return guestRepository.findAll().stream()
                .filter(g -> g.getDeletedAt() == null)
                .map(DtoMapper::toGuestDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public GuestDTO updateGuest(Integer id, GuestDTO guestDTO) {
        Guest guest = guestRepository.findById(id)
                .filter(g -> g.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Guest not found with ID: " + id, HttpStatus.NOT_FOUND));

        guest.setFirstName(guestDTO.getFirstName());
        guest.setLastName(guestDTO.getLastName());
        guest.setEmail(guestDTO.getEmail());
        guest.setPhone(guestDTO.getPhone());
        guest.setDocumentType(guestDTO.getDocumentType());
        guest.setDocumentNumber(guestDTO.getDocumentNumber());
        guest.setNationality(guestDTO.getNationality());

        Guest updatedGuest = guestRepository.save(guest);
        return DtoMapper.toGuestDTO(updatedGuest);
    }

    @Override
    @Transactional
    public void deleteGuest(Integer id) {
        Guest guest = guestRepository.findById(id)
                .filter(g -> g.getDeletedAt() == null)
                .orElseThrow(() -> new CustomException("Guest not found with ID: " + id, HttpStatus.NOT_FOUND));

        // Soft Delete
        guest.setDeletedAt(LocalDateTime.now());
        guestRepository.save(guest);
    }
}
