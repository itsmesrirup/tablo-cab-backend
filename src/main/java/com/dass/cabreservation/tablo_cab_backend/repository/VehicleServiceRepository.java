package com.dass.cabreservation.tablo_cab_backend.repository;

import com.dass.cabreservation.tablo_cab_backend.model.VehicleService;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VehicleServiceRepository extends JpaRepository<VehicleService, Long> {
    List<VehicleService> findByCompanyIdAndAvailableTrue(Long companyId);
}