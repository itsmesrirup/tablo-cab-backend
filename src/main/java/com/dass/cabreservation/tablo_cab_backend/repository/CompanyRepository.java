package com.dass.cabreservation.tablo_cab_backend.repository;

import com.dass.cabreservation.tablo_cab_backend.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findBySlugAndActiveTrue(String slug);
    Optional<Company> findByCustomDomainAndActiveTrue(String domain);
    boolean existsByCustomDomain(String customDomain);
}