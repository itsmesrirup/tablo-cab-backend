package com.dass.cabreservation.tablo_cab_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dass.cabreservation.tablo_cab_backend.exception.BadRequestException;
import com.dass.cabreservation.tablo_cab_backend.exception.ResourceNotFoundException;
import com.dass.cabreservation.tablo_cab_backend.model.Company;
import com.dass.cabreservation.tablo_cab_backend.model.Role;
import com.dass.cabreservation.tablo_cab_backend.model.User;
import com.dass.cabreservation.tablo_cab_backend.repository.CompanyRepository;
import com.dass.cabreservation.tablo_cab_backend.repository.UserRepository;

import lombok.Data;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
@Autowired private UserRepository userRepository;
    @Autowired private CompanyRepository companyRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Data
    public static class CreateCompanyAdminRequest {
        private String email;
        private String password;
        private Long companyId;
    }

    // Only Super Admin can create admin accounts for taxi companies
    @PostMapping("/company-admin")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<User> createCompanyAdmin(@RequestBody CreateCompanyAdminRequest request) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already in use.");
        }

        User admin = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .company(company)
                .role(Role.COMPANY_ADMIN)
                .build();

        return ResponseEntity.ok(userRepository.save(admin));
    }
}
