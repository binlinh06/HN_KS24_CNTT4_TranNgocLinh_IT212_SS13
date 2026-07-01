package com.hotel.management.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CheckinRequest {
    @NotNull(message = "Assigned room ID is required")
    private Integer assignedRoomId;

    @Valid
    @NotNull(message = "OCR document data is required")
    private GuestDTO ocrDocumentData;
}
