package com.dass.cabreservation.tablo_cab_backend.controller;

import com.dass.cabreservation.tablo_cab_backend.exception.ResourceNotFoundException;
import com.dass.cabreservation.tablo_cab_backend.model.Company;
import com.dass.cabreservation.tablo_cab_backend.model.PopularDestination;
import com.dass.cabreservation.tablo_cab_backend.repository.CompanyRepository;
import com.dass.cabreservation.tablo_cab_backend.repository.PopularDestinationRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PopularDestinationController {

    @Autowired private PopularDestinationRepository destinationRepository;
    @Autowired private CompanyRepository companyRepository;

    @GetMapping("/public/companies/{companyId}/destinations")
    public List<PopularDestination> getDestinationsForCompany(@PathVariable Long companyId) {
        return destinationRepository.findByCompanyId(companyId);
    }

    // ✅ Clean DTO for incoming request
    @Data
    public static class CreateDestinationRequest {
        private Long companyId;
        private String name;
        private String address;
        private Double lat;
        private Double lon;
        private String iconEmoji;
        private String imageUrl; 
    }

    @PostMapping("/admin/destinations")
    public PopularDestination createDestination(@RequestBody CreateDestinationRequest request) {
        if (request.getCompanyId() == null) {
            throw new IllegalArgumentException("Company ID is required");
        }
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + request.getCompanyId()));

        PopularDestination destination = new PopularDestination();
        destination.setCompany(company);
        destination.setName(request.getName());
        destination.setAddress(request.getAddress());
        destination.setLat(request.getLat() != null ? request.getLat() : 48.5734);
        destination.setLon(request.getLon() != null ? request.getLon() : 7.7521);
        destination.setIconEmoji(request.getIconEmoji() != null ? request.getIconEmoji() : "📍");
        destination.setImageUrl(request.getImageUrl());

        return destinationRepository.save(destination);
    }

    // ADMIN: Update an existing destination shortcut
    @PutMapping("/admin/destinations/{id}")
    public PopularDestination updateDestination(@PathVariable Long id, @RequestBody CreateDestinationRequest request) {
        PopularDestination destination = destinationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Destination not found with id: " + id));

        destination.setName(request.getName());
        destination.setAddress(request.getAddress());
        if (request.getLat() != null) destination.setLat(request.getLat());
        if (request.getLon() != null) destination.setLon(request.getLon());
        if (request.getIconEmoji() != null) destination.setIconEmoji(request.getIconEmoji());
        if (request.getImageUrl() != null) destination.setImageUrl(request.getImageUrl());

        return destinationRepository.save(destination);
    }

    @DeleteMapping("/admin/destinations/{id}")
    public ResponseEntity<Void> deleteDestination(@PathVariable Long id) {
        destinationRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}