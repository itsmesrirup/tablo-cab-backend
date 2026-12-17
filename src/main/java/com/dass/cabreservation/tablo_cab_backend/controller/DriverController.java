package com.dass.cabreservation.tablo_cab_backend.controller;

import com.dass.cabreservation.tablo_cab_backend.exception.ResourceNotFoundException;
import com.dass.cabreservation.tablo_cab_backend.model.Company;
import com.dass.cabreservation.tablo_cab_backend.model.Driver;
import com.dass.cabreservation.tablo_cab_backend.repository.CompanyRepository;
import com.dass.cabreservation.tablo_cab_backend.repository.DriverRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drivers")
public class DriverController {

    @Autowired private DriverRepository driverRepository;
    @Autowired private CompanyRepository companyRepository;

    @GetMapping("/company/{companyId}")
    public List<Driver> getDrivers(@PathVariable Long companyId) {
        return driverRepository.findByCompanyIdAndActiveTrue(companyId);
    }

    // DTO for incoming driver creation request
    @Data
    public static class CreateDriverRequest {
        private String name;
        private String phoneNumber;
        private Long companyId;
    }

    @PostMapping
    public Driver createDriver(@RequestBody CreateDriverRequest request) {
        // 1. Fetch the actual Company from DB
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + request.getCompanyId()));

        // 2. Create and link driver
        Driver driver = new Driver();
        driver.setName(request.getName());
        driver.setPhoneNumber(request.getPhoneNumber());
        driver.setCompany(company);
        driver.setActive(true);

        return driverRepository.save(driver);
    }

    @PutMapping("/{id}")
    public Driver updateDriver(@PathVariable Long id, @RequestBody CreateDriverRequest request) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found with id: " + id));

        driver.setName(request.getName());
        driver.setPhoneNumber(request.getPhoneNumber());

        if (request.getCompanyId() != null) {
            Company company = companyRepository.findById(request.getCompanyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
            driver.setCompany(company);
        }

        return driverRepository.save(driver);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDriver(@PathVariable Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
        driverRepository.delete(driver);
        return ResponseEntity.noContent().build();
    }
}