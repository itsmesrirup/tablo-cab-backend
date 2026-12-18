package com.dass.cabreservation.tablo_cab_backend.repository;

import com.dass.cabreservation.tablo_cab_backend.model.PopularDestination;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PopularDestinationRepository extends JpaRepository<PopularDestination, Long> {
    List<PopularDestination> findByCompanyId(Long companyId);
}