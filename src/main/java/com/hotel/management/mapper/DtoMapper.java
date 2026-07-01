package com.hotel.management.mapper;

import com.hotel.management.dto.GuestDTO;
import com.hotel.management.entity.Guest;

public class DtoMapper {

    public static Guest toGuest(GuestDTO dto) {
        if (dto == null) return null;
        return Guest.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .documentType(dto.getDocumentType())
                .documentNumber(dto.getDocumentNumber())
                .nationality(dto.getNationality())
                .build();
    }

    public static GuestDTO toGuestDTO(Guest entity) {
        if (entity == null) return null;
        return GuestDTO.builder()
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .documentType(entity.getDocumentType())
                .documentNumber(entity.getDocumentNumber())
                .nationality(entity.getNationality())
                .build();
    }
}
