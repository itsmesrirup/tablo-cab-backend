package com.dass.cabreservation.tablo_cab_backend.model;
import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity @Table(name = "driver") @Data
public class Driver {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String phoneNumber;
    private boolean active = true;

    @ManyToOne @JoinColumn(name = "company_id", nullable = false)
    @JsonIgnore
    private Company company;
}