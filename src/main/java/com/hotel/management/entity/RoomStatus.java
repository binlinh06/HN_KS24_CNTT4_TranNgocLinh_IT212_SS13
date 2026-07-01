package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "room_statuses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_status_id")
    private Integer roomStatusId;

    @Column(name = "status_name", nullable = false, unique = true, length = 50)
    private String statusName;

    // Relationships
    @OneToMany(mappedBy = "roomStatus", fetch = FetchType.LAZY)
    private List<Room> rooms;
}
