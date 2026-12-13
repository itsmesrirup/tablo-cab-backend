package com.dass.cabreservation.tablo_cab_backend.controller;

import com.dass.cabreservation.tablo_cab_backend.model.VehicleService;
import com.dass.cabreservation.tablo_cab_backend.repository.VehicleServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class VehicleServiceController {

    @Autowired private VehicleServiceRepository vehicleServiceRepository;

    // PUBLIC: Get available vehicle services for a company (e.g., when booking a ride)
    @GetMapping("/company/{companyId}")
    public List<VehicleService> getServicesForCompany(@PathVariable Long companyId) {
        return vehicleServiceRepository.findByCompanyIdAndAvailableTrue(companyId);
    }
}