package com.hotel.management.repository;

import com.hotel.management.entity.FolioCharge;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FolioChargeRepository extends JpaRepository<FolioCharge, Integer> {
    List<FolioCharge> findByFolioFolioId(Integer folioId);
}
