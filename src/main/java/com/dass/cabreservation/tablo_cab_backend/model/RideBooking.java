package com.dass.cabreservation.tablo_cab_backend.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "ride_bookings")
@Data
public class RideBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "vehicle_service_id", nullable = false)
    private VehicleService vehicleService;

    @ManyToOne
    @JoinColumn(name = "driver_id")
    private User assignedDriver; // References a User with role DRIVER

    private String assignedDriverName; // e.g. "Jean"

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime bookingTime;

    private LocalDateTime scheduledPickupTime; // Null if booked as ASAP

    // Pickup & Dropoff details
    private String pickupAddress;
    private Double pickupLat;
    private Double pickupLon;

    private String dropoffAddress;
    private Double dropoffLat;
    private Double dropoffLon;

    private double estimatedDistanceKm;
    private double totalPrice;

    @Enumerated(EnumType.STRING)
    private RideStatus status = RideStatus.PENDING_ASSIGNMENT;

    private String paymentIntentId; // Stripe payment reference
    private String offlinePaymentType; // e.g., "CASH", "CARD_TO_DRIVER"

    public String getAssignedDriverName() { return assignedDriverName; }
    public void setAssignedDriverName(String assignedDriverName) { this.assignedDriverName = assignedDriverName; }

    @Transient // Prevents Hibernate from trying to create a column for it in the database
    public String getCompanySlug() {
        return company != null ? company.getSlug() : null;
    }
}