package com.hotel.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckinResponse {
    private Integer reservationId;
    private Integer assignedRoomId;
    private String roomNumber;
    private String status;
    private String keyCardCode;
    private LocalDateTime checkInTime;
}
