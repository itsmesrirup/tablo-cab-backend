package com.dass.cabreservation.tablo_cab_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "vehicle_service")
@Data
public class VehicleService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;        // e.g., "Eco Sedan (1-4 pax)"
    private String description; // e.g., "Comfortable sedan for everyday rides"
    private double baseFare;    // e.g., 5.00 (€)
    private double pricePerKm;  // e.g., 1.80 (€ / km)

    private boolean available = true;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnore
    private Company company;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}