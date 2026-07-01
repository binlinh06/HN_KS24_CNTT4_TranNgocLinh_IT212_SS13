package com.hotel.management.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomSearchResponse {
    private Integer roomTypeId;
    private String name;
    private BigDecimal basePrice;
    private Integer maxOccupancy;
    private String bedType;
    private Integer availableCount;
}
