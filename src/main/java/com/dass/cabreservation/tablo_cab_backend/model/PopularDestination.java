package com.dass.cabreservation.tablo_cab_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity @Table(name = "popular_destinations") @Data
public class PopularDestination {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnore
    private Company company;

    private String name;        // e.g., "Entzheim Airport"
    private String address;     // e.g., "Route de l'Aéroport, 67960 Entzheim"
    private Double lat;
    private Double lon;
    private String iconEmoji;   // e.g., "✈️"
    private String imageUrl; // e.g., Unsplash photo URL for airport, station, monument
}
