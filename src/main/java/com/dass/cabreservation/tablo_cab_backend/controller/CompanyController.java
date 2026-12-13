package com.dass.cabreservation.tablo_cab_backend.controller;

import com.dass.cabreservation.tablo_cab_backend.exception.ResourceNotFoundException;
import com.dass.cabreservation.tablo_cab_backend.model.Company;
import com.dass.cabreservation.tablo_cab_backend.repository.CompanyRepository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/companies")
public class CompanyController {

    @Autowired
    private CompanyRepository companyRepository;

    @GetMapping("/by-slug/{slug}")
    public Company getCompanyBySlug(@PathVariable String slug) {
        return companyRepository.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with slug: " + slug));
    }

    // SUPER ADMIN: Get all companies (active and inactive)
    @GetMapping("/all")
    public List<Company> getAllCompaniesForSuperAdmin() {
        return companyRepository.findAll();
    }

    // SUPER ADMIN: Create a new taxi company
    @PostMapping
    public Company createCompany(@RequestBody Company company) {
        if (company.getSlug() == null || company.getSlug().isEmpty()) {
            String slug = company.getName().toLowerCase().replaceAll("[^a-z0-9]", "-");
            company.setSlug(slug);
        }
        return companyRepository.save(company);
    }

    // SUPER ADMIN: Toggle active status
    @PatchMapping("/{id}/toggle-active")
    public Company toggleCompanyActive(@PathVariable Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        company.setActive(!company.isActive());
        return companyRepository.save(company);
    }

    // SUPER ADMIN: Toggle showPricing for a company
    @PatchMapping("/{id}/toggle-pricing")
    public Company toggleCompanyPricing(@PathVariable Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        company.setShowPricing(!company.isShowPricing());
        return companyRepository.save(company);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Company updateCompany(@PathVariable Long id, @RequestBody Company companyDetails) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        
        company.setName(companyDetails.getName());
        company.setEmail(companyDetails.getEmail());
        company.setPhoneNumber(companyDetails.getPhoneNumber());
        company.setAddress(companyDetails.getAddress());
        if (companyDetails.getCustomDomain() != null) {
            company.setCustomDomain(companyDetails.getCustomDomain());
        }
        
        return companyRepository.save(company);
    }
}