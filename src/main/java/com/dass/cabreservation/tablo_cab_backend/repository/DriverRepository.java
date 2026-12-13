package com.dass.cabreservation.tablo_cab_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dass.cabreservation.tablo_cab_backend.model.Driver;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    List<Driver> findByCompanyIdAndActiveTrue(Long companyId);
}
