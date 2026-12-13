package com.dass.cabreservation.tablo_cab_backend.repository;

import com.dass.cabreservation.tablo_cab_backend.model.RideBooking;
import com.dass.cabreservation.tablo_cab_backend.model.RideStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RideBookingRepository extends JpaRepository<RideBooking, Long> {
    List<RideBooking> findByCompanyIdOrderByIdDesc(Long companyId);
    List<RideBooking> findByCompanyIdAndStatusIn(Long companyId, List<RideStatus> statuses);
    List<RideBooking> findByAssignedDriverIdAndStatusIn(Integer driverId, List<RideStatus> statuses);
}