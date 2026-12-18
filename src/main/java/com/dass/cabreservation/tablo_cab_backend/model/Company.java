package com.dass.cabreservation.tablo_cab_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "company")
@Data
public class Company {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String phoneNumber;
    private String address;
    
    @Column(unique = true)
    private String slug; // e.g., "strasbourg-cabs"
    
    @Column(unique = true)
    private String customDomain; // e.g., "www.strasbourg-cabs.fr"

    @Column(name = "is_active", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean active = true;

    // Stripe Connect integration
    private String stripeAccountId;
    private Boolean stripeDetailsSubmitted = false;
    private Boolean paymentsEnabled = false;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore // ✅ PREVENTS INFINITE RECURSION WHEN FETCHING COMPANY
    private List<User> users = new ArrayList<>();

    @Column(name = "show_pricing", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    private boolean showPricing = true;

    public String getSlug() {
        return slug;
    }
    public void setSlug(String slug) {
        this.slug = slug;
    }
}